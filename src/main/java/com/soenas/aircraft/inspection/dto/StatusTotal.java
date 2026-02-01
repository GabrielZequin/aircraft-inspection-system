package com.soenas.aircraft.inspection.dto;

import com.soenas.aircraft.inspection.model.OilItemStatus;

public record StatusTotal(OilItemStatus status, long total) {
}
