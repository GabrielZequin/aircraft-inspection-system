package com.soenas.aircraft.inspection.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="oil_item_history")
public class OilItemHistory {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false)
    private OilItem oilItem;

    @Column(nullable=false)
    private String fieldName;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private MessageStatus messageStatus;

    @ManyToOne(optional=false)
    private User author;

    @Column(nullable=false)
    private LocalDateTime createdAt;

    @Column(columnDefinition = "TEXT")
    private String oldValue;

    @Column(columnDefinition = "TEXT")
    private String newValue;

    // getters/setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public OilItem getOilItem() {
        return oilItem;
    }

    public void setOilItem(OilItem oilItem) {
        this.oilItem = oilItem;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public MessageStatus getMessageStatus() {
        return messageStatus;
    }

    public void setMessageStatus(MessageStatus messageStatus) {
        this.messageStatus = messageStatus;
    }

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getOldValue() {
        return oldValue;
    }

    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }
}
