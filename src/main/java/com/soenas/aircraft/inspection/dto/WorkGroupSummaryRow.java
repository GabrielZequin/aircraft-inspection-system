package com.soenas.aircraft.inspection.dto;

import com.soenas.aircraft.inspection.model.OilItemStatus;

import java.util.EnumMap;
import java.util.Map;

public class WorkGroupSummaryRow {
    private final int groupNumber;
    private final String groupName;
    private final Map<OilItemStatus, Long> counts = new EnumMap<>(OilItemStatus.class);

    public WorkGroupSummaryRow(int groupNumber, String groupName) {
        this.groupNumber = groupNumber;
        this.groupName = groupName;
        for (OilItemStatus st : OilItemStatus.values()) counts.put(st, 0L);
    }

    public int getGroupNumber() {
        return groupNumber;
    }

    public String getGroupName() {
        return groupName;
    }

    public Map<OilItemStatus, Long> getCounts() {
        return counts;
    }

    public void add(OilItemStatus st, long c) {
        counts.put(st, counts.getOrDefault(st, 0L) + c);
    }

    public long getTotal() {
        return counts.values().stream().mapToLong(Long::longValue).sum();
    }

    public double getPercentClosed() {
        long total = getTotal();
        if (total == 0) return 0.0;
        long closed = counts.getOrDefault(OilItemStatus.CLOSED, 0L)
                + counts.getOrDefault(OilItemStatus.END_OF_LEASE, 0L);
        return (closed * 100.0) / total;
    }

    public void addAllFrom(WorkGroupSummaryRow other) {
        for (OilItemStatus st : OilItemStatus.values()) {
            this.add(st, other.getCounts().getOrDefault(st, 0L));
        }
    }
}
