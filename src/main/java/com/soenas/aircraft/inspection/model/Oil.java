package com.soenas.aircraft.inspection.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="oils",
        uniqueConstraints = @UniqueConstraint(columnNames = {"aircraft_id","work_group_id","sequence"}))
public class Oil {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false)
    @JoinColumn(name="aircraft_id", nullable=false)
    private Aircraft aircraft;

    @ManyToOne(optional=false)
    @JoinColumn(name="work_group_id", nullable=false)
    private WorkGroup workGroup;

    @Column(nullable=false)
    private Integer sequence; // 1,2,3...

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private OilItemStatus status = OilItemStatus.OPEN;

    @ManyToOne
    @JoinColumn(name="last_modified_by")
    private User lastModifiedBy;

    // opcional: mostrar % en cabecera del OIL
    private Double percentClosed = 0.0;

    private LocalDateTime lastModifiedAt;

    public String getOilCode() {
        return workGroup.getNumber() + "." + sequence;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Aircraft getAircraft() {
        return aircraft;
    }

    public void setAircraft(Aircraft aircraft) {
        this.aircraft = aircraft;
    }

    public WorkGroup getWorkGroup() {
        return workGroup;
    }

    public void setWorkGroup(WorkGroup workGroup) {
        this.workGroup = workGroup;
    }

    public Integer getSequence() {
        return sequence;
    }

    public void setSequence(Integer sequence) {
        this.sequence = sequence;
    }


    public OilItemStatus getStatus() {
        return status;
    }

    public void setStatus(OilItemStatus status) {
        this.status = status;
    }

    public Double getPercentClosed() {
        return percentClosed;
    }

    public void setPercentClosed(Double percentClosed) {
        this.percentClosed = percentClosed;
    }

    public LocalDateTime getLastModifiedAt() {
        return lastModifiedAt;
    }

    public void setLastModifiedAt(LocalDateTime lastModifiedAt) {
        this.lastModifiedAt = lastModifiedAt;
    }

    public User getLastModifiedBy() {
        return lastModifiedBy;
    }

    public void setLastModifiedBy(User lastModifiedBy) {
        this.lastModifiedBy = lastModifiedBy;
    }
}
