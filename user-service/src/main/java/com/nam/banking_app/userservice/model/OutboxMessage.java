/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.userservice.model.OutboxMessage
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.Id
 *  jakarta.persistence.Lob
 *  jakarta.persistence.PrePersist
 *  jakarta.persistence.Table
 */
package com.nam.banking_app.userservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name="outbox_messages")
public class OutboxMessage {
    @Id
    @Column(length=36)
    private String id;
    @Column(nullable=false)
    private String aggregateType;
    @Column(nullable=false)
    private String aggregateId;
    @Column(nullable=false)
    private String messageType;
    @Lob
    @Column(columnDefinition="TEXT", nullable=false)
    private String payload;
    @Column(length=20, nullable=false)
    private String status;
    @Column(nullable=false, updatable=false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
        if (this.status == null) {
            this.status = "UNSENT";
        }
    }

}

