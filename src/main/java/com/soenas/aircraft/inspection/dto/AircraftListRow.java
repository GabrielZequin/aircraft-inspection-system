package com.soenas.aircraft.inspection.dto;


public record AircraftListRow(
        String msn,
        String aircraftType,
        String currentRegistry,
        String lessor,
        String lessee,
        long totalItems,
        long closedItems,
        int progressPercent
) {}
