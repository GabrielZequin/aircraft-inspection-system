package com.soenas.aircraft.inspection.repository;

import com.soenas.aircraft.inspection.model.OilItem;
import com.soenas.aircraft.inspection.model.OilItemHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OilItemHistoryRepository extends JpaRepository<OilItemHistory, Long> {
    List<OilItemHistory> findByOilItemIdOrderByCreatedAtDesc(Long oilItemId);
}
