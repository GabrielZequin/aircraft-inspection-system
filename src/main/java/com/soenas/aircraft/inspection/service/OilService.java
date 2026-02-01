package com.soenas.aircraft.inspection.service;

import com.soenas.aircraft.inspection.model.*;
import com.soenas.aircraft.inspection.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class OilService {

    private static final Set<String> ALLOWED_FIELDS = Set.of(
            "reference",
            "statusReferenceRevision",
            "latamDiscrepancy",
            "smbcComment",
            "latamFeedback",
            "resolution"
    );

    private final AircraftRepository aircraftRepo;
    private final WorkGroupRepository wgRepo;
    private final OilRepository oilRepo;
    private final OilItemRepository itemRepo;
    private final OilItemFieldLockRepository lockRepo;
    private final OilItemHistoryRepository historyRepo;

    public OilService(AircraftRepository aircraftRepo,
                      WorkGroupRepository wgRepo,
                      OilRepository oilRepo,
                      OilItemRepository itemRepo,
                      OilItemFieldLockRepository lockRepo,
                      OilItemHistoryRepository historyRepo) {
        this.aircraftRepo = aircraftRepo;
        this.wgRepo = wgRepo;
        this.oilRepo = oilRepo;
        this.itemRepo = itemRepo;
        this.lockRepo = lockRepo;
        this.historyRepo = historyRepo;
    }

    public List<Oil> listOils(String msn, int groupNumber) {
        Aircraft aircraft = aircraftRepo.findByMsn(msn).orElseThrow();
        WorkGroup wg = wgRepo.findByAircraftAndNumber(aircraft, groupNumber).orElseThrow();
        return oilRepo.findByAircraftAndWorkGroupOrderBySequenceAsc(aircraft, wg);
    }

    @Transactional
    public Oil createNewOil(String msn, int groupNumber, User creator, int initialItems) {
        Aircraft aircraft = aircraftRepo.findByMsn(msn).orElseThrow();
        WorkGroup wg = wgRepo.findByAircraftAndNumber(aircraft, groupNumber).orElseThrow();

        int nextSeq = oilRepo.findTopByAircraftAndWorkGroupOrderBySequenceDesc(aircraft, wg)
                .map(o -> o.getSequence() + 1)
                .orElse(1);

        Oil oil = new Oil();
        oil.setAircraft(aircraft);
        oil.setWorkGroup(wg);
        oil.setSequence(nextSeq);
        oil.setStatus(OilItemStatus.OPEN);
        oil.setLastModifiedAt(LocalDateTime.now());
        oil.setLastModifiedBy(creator);

        Oil saved = oilRepo.save(oil);

        // Creamos filas vacías (ej: 10 ítems iniciales; podés cambiarlo)
        for (int i = 1; i <= initialItems; i++) {
            OilItem item = new OilItem();
            item.setOil(saved);
            item.setItemNumber(i);
            item.setLastModifiedAt(LocalDateTime.now());
            item.setLastModifiedBy(creator);
            if (item.getRaisedByInitial() == null) item.setRaisedByInitial(creator.getUsername());
            if (item.getDateRaised() == null) item.setDateRaised(LocalDate.now());
            itemRepo.save(item);

            // Crear locks para cada campo (arrancan unlocked)
            for (String f : ALLOWED_FIELDS) {
                if (!lockRepo.existsByOilItemAndFieldName(item, f)) {
                    OilItemFieldLock lock = new OilItemFieldLock();
                    lock.setOilItem(item);
                    lock.setFieldName(f);
                    lock.setLocked(false);
                    lockRepo.save(lock);
                }
            }

        }

        return saved;
    }

    public Oil getOilOrThrow(String msn, int groupNumber, int sequence) {
        Aircraft aircraft = aircraftRepo.findByMsn(msn).orElseThrow();
        WorkGroup wg = wgRepo.findByAircraftAndNumber(aircraft, groupNumber).orElseThrow();
        return oilRepo.findByAircraftAndWorkGroupAndSequence(aircraft, wg, sequence).orElseThrow();
    }

    public List<OilItem> getItems(Oil oil, OilItemStatus status, String q) {
        return itemRepo.findForOilWithLocks(oil.getId(), status, q);
    }

    public boolean isFieldLocked(OilItem item, String fieldName) {
        return lockRepo.findByOilItemAndFieldName(item, fieldName)
                .map(OilItemFieldLock::isLocked)
                .orElse(false);
    }

    @Transactional
    public void updateItemStatus(Long oilItemId, OilItemStatus newStatus, User actor) {

        OilItem item = itemRepo.findById(oilItemId).orElseThrow();
        OilItemStatus oldStatus = item.getItemStatus();

        if (newStatus == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }

        // no-op
        if (oldStatus == newStatus) {
            return;
        }

        // regla: LESSOR no puede CLOSED ni END_OF_LEASE
        if (actor.getRole() == Role.LESSOR &&
                (newStatus == OilItemStatus.CLOSED || newStatus == OilItemStatus.END_OF_LEASE)) {
            throw new IllegalArgumentException("LESSOR cannot set CLOSED or END OF LEASE.");
        }

        // Raised: solo cuando pasa de OPEN -> primer estado distinto (y solo si no estaba seteado)
        if (oldStatus == OilItemStatus.OPEN && newStatus != OilItemStatus.OPEN) {
            if (item.getDateRaised() == null) item.setDateRaised(java.time.LocalDate.now());
            if (item.getRaisedByInitial() == null) item.setRaisedByInitial(actor.getUsername()); // o initials
        }

        // Closed: cuando entra por primera vez a CLOSED/EOL
        boolean closing = (newStatus == OilItemStatus.CLOSED || newStatus == OilItemStatus.END_OF_LEASE);
        boolean wasClosing = (oldStatus == OilItemStatus.CLOSED || oldStatus == OilItemStatus.END_OF_LEASE);

        if (closing && !wasClosing) {
            if (item.getDateClosed() == null) item.setDateClosed(java.time.LocalDate.now());
            if (item.getClosedByInitial() == null) item.setClosedByInitial(actor.getUsername()); // o initials
        }

        String oldValue = oldStatus != null ? oldStatus.name() : null;

        item.setItemStatus(newStatus);
        item.setLastModifiedAt(LocalDateTime.now());
        item.setLastModifiedBy(actor);
        itemRepo.save(item);

        logHistory(item, "itemStatus", oldValue, newStatus.name(), actor, MessageStatus.SENT);

        recalcPercentClosed(item.getOil(), actor);
        touchOil(item.getOil(), actor);
    }

    @Transactional
    public void saveFieldDraft(Long oilItemId, String fieldName, String newValue, User actor) {
        validateField(fieldName);

        OilItem item = itemRepo.findById(oilItemId).orElseThrow();

        if (isItemClosed(item)) {
            throw new IllegalStateException("Item is CLOSED / END OF LEASE. No further edits allowed.");
        }

        if (isFieldLocked(item, fieldName)) {
            throw new IllegalStateException("Field is locked (SENT).");
        }

        String oldValue = getFieldValue(item, fieldName);
        setFieldValue(item, fieldName, newValue);

        item.setLastModifiedAt(LocalDateTime.now());
        item.setLastModifiedBy(actor);
        itemRepo.save(item);

        logHistory(item, fieldName, oldValue, newValue, actor, MessageStatus.DRAFT);
        touchOil(item.getOil(), actor);
    }
    @Transactional
    public void sendField(Long oilItemId, String fieldName, String newValue, User actor) {
        validateField(fieldName);
        validateRoleForField(fieldName, actor);

        OilItem item = itemRepo.findById(oilItemId).orElseThrow();

        if (isItemClosed(item)) {
            throw new IllegalStateException("Item is CLOSED / END OF LEASE. No further edits allowed.");
        }

        OilItemFieldLock lock = lockRepo.findByOilItemAndFieldName(item, fieldName).orElseThrow();

        String oldValue = getFieldValue(item, fieldName);

        String trimmed = (newValue == null) ? "" : newValue.trim();
        if (trimmed.isBlank()) {
            throw new IllegalStateException("Value cannot be empty.");
        }

        // límites (ajustalos a tu gusto)
        final int MAX_ENTRY_CHARS = 500;
        final int MAX_TOTAL_CHARS = 10_000;

        if (trimmed.length() > MAX_ENTRY_CHARS) {
            throw new IllegalStateException("Message too long (max " + MAX_ENTRY_CHARS + " chars).");
        }

        LocalDateTime now = LocalDateTime.now();

        // 26-Jan-26 15:12 | soenas | text...
        String stamp = now.format(java.time.format.DateTimeFormatter.ofPattern("dd-MMM-yy HH:mm"));
        String appendedLine = stamp + " | " + actor.getUsername() + " | " + trimmed;

        String finalValue;
        if (oldValue == null || oldValue.isBlank()) {
            finalValue = appendedLine;
        } else {
            finalValue = oldValue + "\n" + appendedLine;
        }

        if (finalValue.length() > MAX_TOTAL_CHARS) {
            throw new IllegalStateException("Field content too large (max " + MAX_TOTAL_CHARS + " chars).");
        }

        setFieldValue(item, fieldName, finalValue);

        item.setLastModifiedAt(now);
        item.setLastModifiedBy(actor);
        itemRepo.save(item);

        // lock desde el primer send (append-only)
        if (!lock.isLocked()) {
            lock.setLocked(true);
            lockRepo.save(lock);
        }

        logHistory(item, fieldName, oldValue, appendedLine, actor, MessageStatus.SENT);
        touchOil(item.getOil(), actor);
    }

    //VALIDA USUARIO PARA INGRESAR TEXTO (SOENAS Y LESSOR)
    private void validateRoleForField(String fieldName, User actor) {
        Role r = actor.getRole();

        boolean soenas = (r == Role.SOENAS_ADMIN || r == Role.SOENAS_CONSULTANT);

        switch (fieldName) {
            case "smbcComment" -> {
                if (r != Role.LESSOR) throw new IllegalStateException("Only LESSOR can write SMBC Comment.");
            }
            case "reference", "statusReferenceRevision", "latamDiscrepancy", "latamFeedback" -> {
                if (!soenas) throw new IllegalStateException("Only SOENAS can write this field.");
            }
            case "resolution" -> {
                // libre o restringilo (por ahora lo dejo libre)
            }
            default -> throw new IllegalArgumentException("Invalid field: " + fieldName);
        }
    }

    private void validateField(String fieldName) {
        if (!ALLOWED_FIELDS.contains(fieldName)) {
            throw new IllegalArgumentException("Invalid field: " + fieldName);
        }
    }

    private void touchOil(Oil oil, User actor) {
        oil.setLastModifiedAt(LocalDateTime.now());
        oil.setLastModifiedBy(actor);
        oilRepo.save(oil);
    }

    private void logHistory(OilItem item, String field, String oldV, String newV, User actor, MessageStatus st) {
        OilItemHistory h = new OilItemHistory();
        h.setOilItem(item);
        h.setFieldName(field);
        h.setOldValue(oldV);
        h.setNewValue(newV);
        h.setAuthor(actor);
        h.setMessageStatus(st);
        h.setCreatedAt(LocalDateTime.now());
        historyRepo.save(h);
    }

    // ------- getters/setters dinámicos -------
    private String getFieldValue(OilItem item, String field) {
        return switch (field) {
            case "reference" -> item.getReference();
            case "statusReferenceRevision" -> item.getStatusReferenceRevision();
            case "latamDiscrepancy" -> item.getLatamDiscrepancy();
            case "smbcComment" -> item.getSmbcComment();
            case "latamFeedback" -> item.getLatamFeedback();
            case "resolution" -> item.getResolution();
            default -> null;
        };
    }

    private void setFieldValue(OilItem item, String field, String value) {
        switch (field) {
            case "reference" -> item.setReference(value);
            case "statusReferenceRevision" -> item.setStatusReferenceRevision(value);
            case "latamDiscrepancy" -> item.setLatamDiscrepancy(value);
            case "smbcComment" -> item.setSmbcComment(value);
            case "latamFeedback" -> item.setLatamFeedback(value);
            case "resolution" -> item.setResolution(value);
        }
    }

    private void recalcPercentClosed(Oil oil, User actor) {
        long total = itemRepo.countByOil(oil);

        if (total == 0) {
            oil.setPercentClosed(0.0);
            oilRepo.save(oil);
            return;
        }

        long closed = itemRepo.countByOilAndItemStatusIn(
                oil,
                List.of(OilItemStatus.CLOSED, OilItemStatus.END_OF_LEASE)
        );

        double pct = (closed * 100.0) / total;
        oil.setPercentClosed(pct);
        oilRepo.save(oil);
    }
    private boolean isItemClosed(OilItem item) {
        return item.getItemStatus() == OilItemStatus.CLOSED
                || item.getItemStatus() == OilItemStatus.END_OF_LEASE;
    }
    public List<OilItemHistory> getItemHistory(Long itemId) {
        return historyRepo.findByOilItemIdOrderByCreatedAtDesc(itemId);
    }

}

