package com.soenas.aircraft.inspection.model;

import jakarta.persistence.*;

@Entity
@Table(name="oil_item_field_locks",
        uniqueConstraints = @UniqueConstraint(columnNames = {"oil_item_id","fieldName"}))
public class OilItemFieldLock {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false)
    private OilItem oilItem;

    @Column(nullable=false)
    private String fieldName; // "latamDiscrepancy", "smbcComment", etc.

    private boolean locked = false;

    // getters/setters

    public OilItem getOilItem() {
        return oilItem;
    }

    public void setOilItem(OilItem oilItem) {
        this.oilItem = oilItem;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }
}

