package com.soenas.aircraft.inspection.repository;

import com.soenas.aircraft.inspection.model.Aircraft;
import com.soenas.aircraft.inspection.model.Oil;
import com.soenas.aircraft.inspection.model.WorkGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OilRepository extends JpaRepository<Oil, Long> {
    List<Oil> findByAircraftAndWorkGroupOrderBySequenceAsc(Aircraft aircraft, WorkGroup workGroup);
    Optional<Oil> findByAircraftAndWorkGroupAndSequence(Aircraft aircraft, WorkGroup workGroup, Integer sequence);
    Optional<Oil> findTopByAircraftAndWorkGroupOrderBySequenceDesc(Aircraft aircraft, WorkGroup workGroup);
}
