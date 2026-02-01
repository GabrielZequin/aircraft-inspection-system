package com.soenas.aircraft.inspection.repository;

import com.soenas.aircraft.inspection.model.OilItem;
import com.soenas.aircraft.inspection.model.OilItemFieldLock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OilItemFieldLockRepository extends JpaRepository<OilItemFieldLock, Long> {
    Optional<OilItemFieldLock> findByOilItemAndFieldName(OilItem oilItem, String fieldName);
    boolean existsByOilItemAndFieldName(OilItem oilItem, String fieldName);

}
