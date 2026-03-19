/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.userservice.model.OutboxMessage
 *  com.nam.banking_app.userservice.repository.OutboxRepository
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.nam.banking_app.userservice.repository;

import com.nam.banking_app.userservice.model.OutboxMessage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OutboxRepository
extends JpaRepository<OutboxMessage, String> {
    List<OutboxMessage> findByStatus(String var1);
}

