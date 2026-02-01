package com.soenas.aircraft.inspection.repository;

import com.soenas.aircraft.inspection.model.Aircraft;
import com.soenas.aircraft.inspection.model.WorkGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkGroupRepository extends JpaRepository<WorkGroup, Long> {
    Optional<WorkGroup> findByAircraftAndNumber(Aircraft aircraft, Integer number);
    List<WorkGroup> findByAircraft_MsnOrderByNumberAsc(String msn);

    boolean existsByAircraft_IdAndNumber(Long aircraftId, Integer number);
    java.util.Optional<com.soenas.aircraft.inspection.model.WorkGroup>
    findByAircraft_MsnAndNumber(String msn, Integer number);
}