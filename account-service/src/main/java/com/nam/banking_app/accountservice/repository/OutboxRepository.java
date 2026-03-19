/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.accountservice.model.OutboxMessage
 *  com.nam.banking_app.accountservice.repository.OutboxRepository
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.nam.banking_app.accountservice.repository;

import com.nam.banking_app.accountservice.model.OutboxMessage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OutboxRepository
extends JpaRepository<OutboxMessage, String> {
    List<OutboxMessage> findByStatus(String var1);
}

