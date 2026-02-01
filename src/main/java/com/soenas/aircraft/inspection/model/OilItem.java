package com.soenas.aircraft.inspection.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "oil_items",
        uniqueConstraints = @UniqueConstraint(columnNames = {"oil_id", "itemNumber"})
)
public class OilItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "oil_id", nullable = false)
    private Oil oil;

    @Column(nullable = false)
    private Integer itemNumber; // 1..N

    private String reference;

    private String statusReferenceRevision;

    @Column(columnDefinition = "TEXT")
    private String latamDiscrepancy;

    @Column(columnDefinition = "TEXT")
    private String smbcComment;

    @Column(columnDefinition = "TEXT")
    private String latamFeedback;

    @Column(columnDefinition = "TEXT")
    private String resolution;

    // ===== Columnas extra tipo Excel =====
    @Column(name = "nrc_number")
    private String nrcNumber;             // "Resolution (NRC #)" si querés separar

    @Column(name = "raised_by_initial")
    private String raisedByInitial;       // "FD"

    @Column(name = "date_raised")
    private LocalDate dateRaised;         // 31-Dec-25

    @Column(name = "date_closed")
    private LocalDate dateClosed;

    @Column(name = "closed_by_initial")
    private String closedByInitial;

    // ===== Last update/user =====
    private LocalDateTime lastModifiedAt;

    @ManyToOne
    @JoinColumn(name = "last_modified_by_id")
    private User lastModifiedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OilItemStatus itemStatus = OilItemStatus.OPEN;

    @OneToMany(mappedBy = "oilItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OilItemFieldLock> fieldLocks = new ArrayList<>();


    @Transient
    public String getDisplayCode() {
        if (oil == null || oil.getWorkGroup() == null || itemNumber == null) return "";
        return oil.getWorkGroup().getNumber() + "." + itemNumber;
    }

    // ===== Getters/Setters =====

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Oil getOil() { return oil; }
    public void setOil(Oil oil) { this.oil = oil; }

    public Integer getItemNumber() { return itemNumber; }
    public void setItemNumber(Integer itemNumber) { this.itemNumber = itemNumber; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public String getStatusReferenceRevision() { return statusReferenceRevision; }
    public void setStatusReferenceRevision(String statusReferenceRevision) { this.statusReferenceRevision = statusReferenceRevision; }

    public String getLatamDiscrepancy() { return latamDiscrepancy; }
    public void setLatamDiscrepancy(String latamDiscrepancy) { this.latamDiscrepancy = latamDiscrepancy; }

    public String getSmbcComment() { return smbcComment; }
    public void setSmbcComment(String smbcComment) { this.smbcComment = smbcComment; }

    public String getLatamFeedback() { return latamFeedback; }
    public void setLatamFeedback(String latamFeedback) { this.latamFeedback = latamFeedback; }

    public String getResolution() { return resolution; }
    public void setResolution(String resolution) { this.resolution = resolution; }

    public String getNrcNumber() { return nrcNumber; }
    public void setNrcNumber(String nrcNumber) { this.nrcNumber = nrcNumber; }

    public String getRaisedByInitial() { return raisedByInitial; }
    public void setRaisedByInitial(String raisedByInitial) { this.raisedByInitial = raisedByInitial; }

    public LocalDate getDateRaised() { return dateRaised; }
    public void setDateRaised(LocalDate dateRaised) { this.dateRaised = dateRaised; }

    public LocalDate getDateClosed() { return dateClosed; }
    public void setDateClosed(LocalDate dateClosed) { this.dateClosed = dateClosed; }

    public String getClosedByInitial() { return closedByInitial; }
    public void setClosedByInitial(String closedByInitial) { this.closedByInitial = closedByInitial; }

    public LocalDateTime getLastModifiedAt() { return lastModifiedAt; }
    public void setLastModifiedAt(LocalDateTime lastModifiedAt) { this.lastModifiedAt = lastModifiedAt; }

    public User getLastModifiedBy() { return lastModifiedBy; }
    public void setLastModifiedBy(User lastModifiedBy) { this.lastModifiedBy = lastModifiedBy; }

    public OilItemStatus getItemStatus() { return itemStatus; }
    public void setItemStatus(OilItemStatus itemStatus) { this.itemStatus = itemStatus; }

    //HELPER
    public boolean isFieldLocked(String fieldName) {
        if (fieldLocks == null) return false;
        return fieldLocks.stream()
                .anyMatch(l -> fieldName.equals(l.getFieldName()) && l.isLocked());
    }

    public OilItemFieldLock getLock(String fieldName) {
        if (fieldLocks == null) return null;
        return fieldLocks.stream()
                .filter(l -> fieldName.equals(l.getFieldName()))
                .findFirst()
                .orElse(null);
    }

}
