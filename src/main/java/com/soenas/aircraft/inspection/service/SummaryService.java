package com.soenas.aircraft.inspection.service;

import java.util.EnumMap;
import java.util.Map;

import com.soenas.aircraft.inspection.dto.StatusTotal;
import com.soenas.aircraft.inspection.dto.WorkGroupSummaryRow;
import com.soenas.aircraft.inspection.model.Aircraft;
import com.soenas.aircraft.inspection.model.OilItemStatus;
import com.soenas.aircraft.inspection.model.WorkGroup;
import com.soenas.aircraft.inspection.repository.AircraftRepository;
import com.soenas.aircraft.inspection.repository.OilItemRepository;
import com.soenas.aircraft.inspection.repository.WorkGroupRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SummaryService {

    private final AircraftRepository aircraftRepo;
    private final WorkGroupRepository wgRepo;
    private final OilItemRepository oilItemRepo;

    public SummaryService(AircraftRepository aircraftRepo,
                          WorkGroupRepository wgRepo,
                          OilItemRepository oilItemRepo) {
        this.aircraftRepo = aircraftRepo;
        this.wgRepo = wgRepo;
        this.oilItemRepo = oilItemRepo;
    }

    public Aircraft getAircraftOrThrow(String msn) {
        return aircraftRepo.findByMsn(msn).orElseThrow(() -> new RuntimeException("Aircraft not found"));
    }

    public List<WorkGroupSummaryRow> buildSummaryRows(String msn) {
        // 1) traer workgroups del aircraft (incluye los que no tienen items)
        List<WorkGroup> groups = wgRepo.findByAircraft_MsnOrderByNumberAsc(msn);

        Map<Integer, WorkGroupSummaryRow> map = new LinkedHashMap<>();
        for (WorkGroup g : groups) {
            map.put(g.getNumber(), new WorkGroupSummaryRow(g.getNumber(), g.getName()));
        }

        // 2) aplicar conteos reales
        List<Object[]> rows = oilItemRepo.countByGroupAndStatus(msn);
        for (Object[] r : rows) {
            Integer groupNumber = (Integer) r[0];
            OilItemStatus status = (OilItemStatus) r[1];
            Long count = (Long) r[2];

            map.computeIfAbsent(groupNumber, n -> new WorkGroupSummaryRow(n, "Group " + n))
                    .add(status, count);
        }

        // TOTAL row
        WorkGroupSummaryRow total = new WorkGroupSummaryRow(0, "TOTAL");
        for (WorkGroupSummaryRow r : map.values()) {
            total.addAllFrom(r);
        }

        var result = new ArrayList<>(map.values());
        result.add(total);
        return result;
    }


    public List<StatusTotal> buildStatusTotals(String msn) {
        return oilItemRepo.countTotalsByStatus(msn);
    }

    public Map<String, Long> buildCountsForGroup(String msn, int groupNumber) {

        Map<String, Long> result = new LinkedHashMap<>();

        // inicializa todos los estados en 0 (en orden del enum)
        for (OilItemStatus s : OilItemStatus.values()) {
            result.put(s.name(), 0L);
        }

        // query real (status, count)
        List<Object[]> rows = oilItemRepo.countByMsnAndGroupNumber(msn, groupNumber);

        for (Object[] r : rows) {
            OilItemStatus status = (OilItemStatus) r[0];
            Long count = (Long) r[1];
            result.put(status.name(), count);
        }

        return result;
    }


}

