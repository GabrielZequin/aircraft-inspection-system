package com.soenas.aircraft.inspection.model;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.time.LocalDate;

@Entity
public class Aircraft {

    @Id
    @GeneratedValue
    private Long id;

    @Column(unique = true)
    private String msn;

    @Column(nullable = false)
    private boolean closed = false;

    private java.time.LocalDateTime closedAt;

    @ManyToOne
    @JoinColumn(name = "closed_by_id")
    private User closedBy;

    private String aircraftType;   // A320-271N
    private String currentRegistry;
    private String futureRegistry;

    private Integer tsn;
    private Integer csn;
    private LocalDate dom;

    private String lessor;

    //Constructores
    public Aircraft(){}

    public Aircraft(Long id, String msn, String aircraftType, String currentRegistry,
                    String futureRegistry, Integer tsn, Integer csn, LocalDate dom,
                    String lessor, String lessee) {
        this.id = id;
        this.msn = msn;
        this.aircraftType = aircraftType;
        this.currentRegistry = currentRegistry;
        this.futureRegistry = futureRegistry;
        this.tsn = tsn;
        this.csn = csn;
        this.dom = dom;
        this.lessor = lessor;
        this.lessee = lessee;
    }

    //Getter y Setter
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMsn() {
        return msn;
    }

    public void setMsn(String msn) {
        this.msn = msn;
    }

    public String getAircraftType() {
        return aircraftType;
    }

    public void setAircraftType(String aircraftType) {
        this.aircraftType = aircraftType;
    }

    public String getCurrentRegistry() {
        return currentRegistry;
    }

    public void setCurrentRegistry(String currentRegistry) {
        this.currentRegistry = currentRegistry;
    }

    public String getFutureRegistry() {
        return futureRegistry;
    }

    public void setFutureRegistry(String futureRegistry) {
        this.futureRegistry = futureRegistry;
    }

    public Integer getTsn() {
        return tsn;
    }

    public void setTsn(Integer tsn) {
        this.tsn = tsn;
    }

    public Integer getCsn() {
        return csn;
    }

    public void setCsn(Integer csn) {
        this.csn = csn;
    }

    public LocalDate getDom() {
        return dom;
    }

    public void setDom(LocalDate dom) {
        this.dom = dom;
    }

    public String getLessor() {
        return lessor;
    }

    public void setLessor(String lessor) {
        this.lessor = lessor;
    }

    public String getLessee() {
        return lessee;
    }
    public boolean isClosed() { return closed; }
    public void setClosed(boolean closed) { this.closed = closed; }

    public java.time.LocalDateTime getClosedAt() { return closedAt; }
    public void setClosedAt(java.time.LocalDateTime closedAt) { this.closedAt = closedAt; }

    public User getClosedBy() { return closedBy; }
    public void setClosedBy(User closedBy) { this.closedBy = closedBy; }

    public void setLessee(String lessee) {
        this.lessee = lessee;
    }

    private String lessee;
}
