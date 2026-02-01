package com.soenas.aircraft.inspection.repository;

import com.soenas.aircraft.inspection.dto.StatusTotal;
import com.soenas.aircraft.inspection.model.Oil;
import com.soenas.aircraft.inspection.model.OilItem;
import com.soenas.aircraft.inspection.model.OilItemStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OilItemRepository extends JpaRepository<OilItem, Long> {
    Optional<OilItem> findByIdAndOil_Id(Long id, Long oilId);
    List<OilItem> findByOilOrderByItemNumberAsc(Oil oil);

    long countByOil(Oil oil);

    long countByOilAndItemStatusIn(Oil oil, List<OilItemStatus> statuses);

    // Conteo por WorkGroup.number + itemStatus para un MSN
    @Query("""
        select oi.oil.workGroup.number, oi.itemStatus, count(oi)
        from OilItem oi
        where oi.oil.aircraft.msn = :msn
        group by oi.oil.workGroup.number, oi.itemStatus
        """)
    List<Object[]> countByGroupAndStatus(@Param("msn") String msn);

    // Totales globales por status para un MSN (donut)
    @Query("""
        select new com.soenas.aircraft.inspection.dto.StatusTotal(oi.itemStatus, count(oi))
        from OilItem oi
        where oi.oil.aircraft.msn = :msn
        group by oi.itemStatus
        """)
    List<StatusTotal> countTotalsByStatus(@Param("msn") String msn);

    // Conteo por status para UN workgroup dentro de un MSN (pantalla detail)
    @Query("""
        select oi.itemStatus, count(oi)
        from OilItem oi
        where oi.oil.aircraft.msn = :msn
          and oi.oil.workGroup.number = :groupNumber
        group by oi.itemStatus
        """)
    List<Object[]> countByMsnAndGroupNumber(@Param("msn") String msn,
                                            @Param("groupNumber") int groupNumber);

    @Query("""
        select i
        from OilItem i
        where i.oil.id = :oilId
          and (:status is null or i.itemStatus = :status)
          and (
            :q is null or :q = '' or
            lower(coalesce(i.reference,'')) like lower(concat('%', :q, '%')) or
            lower(coalesce(i.latamDiscrepancy,'')) like lower(concat('%', :q, '%'))
          )
        order by i.itemNumber asc
    """)
    List<OilItem> findForOil(@Param("oilId") Long oilId,
                             @Param("status") OilItemStatus status,
                             @Param("q") String q);

    long countByOilId(Long oilId);

    @Query("""
    select distinct i
    from OilItem i
    left join fetch i.fieldLocks fl
    where i.oil.id = :oilId
      and (:status is null or i.itemStatus = :status)
      and (
        :q is null or :q = '' or
        lower(coalesce(i.reference,'')) like lower(concat('%', :q, '%')) or
        lower(coalesce(i.latamDiscrepancy,'')) like lower(concat('%', :q, '%'))
      )
    order by i.itemNumber asc
    """)
    List<OilItem> findForOilWithLocks(@Param("oilId") Long oilId,
                                      @Param("status") OilItemStatus status,
                                      @Param("q") String q);


}
