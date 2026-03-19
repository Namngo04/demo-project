/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.transactionservice.model.Transaction
 *  com.nam.banking_app.transactionservice.repository.TransactionRepository
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.Pageable
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.nam.banking_app.transactionservice.repository;

import com.nam.banking_app.transactionservice.model.Transaction;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository
extends JpaRepository<Transaction, Long> {
    Page<Transaction> findBySenderAccountIdOrReceiverAccountId(String var1, String var2, Pageable var3);

    Optional<Transaction> findByTransactionId(String var1);

    List<Transaction> findByStatusAndTimestampBefore(String var1, LocalDateTime var2);
}

