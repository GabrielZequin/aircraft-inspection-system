package com.soenas.aircraft.inspection.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "work_groups",
        uniqueConstraints = @UniqueConstraint(columnNames = {"aircraft_id", "number"})
)
public class WorkGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer number;   // 1..13

    @Column(nullable = false, length = 100)
    private String name;      // Physical, Aircraft ADs, etc.

    // Relación con Aircraft
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;

    // Constructor vacío (obligatorio para JPA)
    public WorkGroup() {
    }

    // Constructor con parámetros
    public WorkGroup(Integer number, String name, Aircraft aircraft) {
        this.number = number;
        this.name = name;
        this.aircraft = aircraft;
    }

    // Getters & Setters
    public Long getId() {
        return id;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Aircraft getAircraft() {
        return aircraft;
    }

    public void setAircraft(Aircraft aircraft) {
        this.aircraft = aircraft;
    }
}
