/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.transactionservice.dto.TransactionDto
 */
package com.nam.banking_app.transactionservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDto {
    private String transactionId;
    private String transactionType;
    private BigDecimal amount;
    private String senderAccountId;
    private String receiverAccountId;
    private String description;
    private LocalDateTime timestamp;
    private String status;
}
