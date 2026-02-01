package com.soenas.aircraft.inspection.repository;


import com.soenas.aircraft.inspection.dto.AircraftListRow;
import com.soenas.aircraft.inspection.model.Aircraft;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AircraftRepository extends JpaRepository<Aircraft, Long> {
    Optional<Aircraft> findByMsn(String msn);

    @Query("""
        select new com.soenas.aircraft.inspection.dto.AircraftListRow(
            a.msn,
            a.aircraftType,
            a.currentRegistry,
            a.lessor,
            a.lessee,
            count(oi),
            sum(case when oi.itemStatus = com.soenas.aircraft.inspection.model.OilItemStatus.CLOSED then 1 else 0 end),
            cast(
                case when count(oi) = 0 then 0
                     else (sum(case when oi.itemStatus = com.soenas.aircraft.inspection.model.OilItemStatus.CLOSED then 1 else 0 end) * 100) / count(oi)
                end
            as integer)
        )
        from Aircraft a
        left join Oil o on o.aircraft = a
        left join OilItem oi on oi.oil = o
        group by a.msn, a.aircraftType, a.currentRegistry, a.lessor, a.lessee
        order by a.msn asc
    """)
    List<AircraftListRow> findFleetRows();
}

