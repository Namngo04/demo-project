package com.nam.banking_app.accountservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;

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
    @JdbcTypeCode(value=3001)
    @Column(name="payload", nullable=false)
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

