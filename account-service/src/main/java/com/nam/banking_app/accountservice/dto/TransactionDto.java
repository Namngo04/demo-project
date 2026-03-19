/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.accountservice.dto.TransactionDto
 */
package com.nam.banking_app.accountservice.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Setter
@Getter
public class TransactionDto {
    private String transactionId;
    private String transactionType;
    private BigDecimal amount;
    private String senderAccountId;
    private String receiverAccountId;
    private String description;
    private LocalDateTime timestamp;
    private String status;

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof TransactionDto other)) {
            return false;
        }
        if (!other.canEqual(this)) {
            return false;
        }
        String this$transactionId = this.getTransactionId();
        String other$transactionId = other.getTransactionId();
        if (!Objects.equals(this$transactionId, other$transactionId)) {
            return false;
        }
        String this$transactionType = this.getTransactionType();
        String other$transactionType = other.getTransactionType();
        if (!Objects.equals(this$transactionType, other$transactionType)) {
            return false;
        }
        BigDecimal this$amount = this.getAmount();
        BigDecimal other$amount = other.getAmount();
        if (!Objects.equals(this$amount, other$amount)) {
            return false;
        }
        String this$senderAccountId = this.getSenderAccountId();
        String other$senderAccountId = other.getSenderAccountId();
        if (!Objects.equals(this$senderAccountId, other$senderAccountId)) {
            return false;
        }
        String this$receiverAccountId = this.getReceiverAccountId();
        String other$receiverAccountId = other.getReceiverAccountId();
        if (!Objects.equals(this$receiverAccountId, other$receiverAccountId)) {
            return false;
        }
        String this$description = this.getDescription();
        String other$description = other.getDescription();
        if (!Objects.equals(this$description, other$description)) {
            return false;
        }
        LocalDateTime this$timestamp = this.getTimestamp();
        LocalDateTime other$timestamp = other.getTimestamp();
        if (!Objects.equals(this$timestamp, other$timestamp)) {
            return false;
        }
        String this$status = this.getStatus();
        String other$status = other.getStatus();
        return Objects.equals(this$status, other$status);
    }

    protected boolean canEqual(Object other) {
        return other instanceof TransactionDto;
    }

    public int hashCode() {
        int result = 1;
        String $transactionId = this.getTransactionId();
        result = result * 59 + ($transactionId == null ? 43 : $transactionId.hashCode());
        String $transactionType = this.getTransactionType();
        result = result * 59 + ($transactionType == null ? 43 : $transactionType.hashCode());
        BigDecimal $amount = this.getAmount();
        result = result * 59 + ($amount == null ? 43 : $amount.hashCode());
        String $senderAccountId = this.getSenderAccountId();
        result = result * 59 + ($senderAccountId == null ? 43 : $senderAccountId.hashCode());
        String $receiverAccountId = this.getReceiverAccountId();
        result = result * 59 + ($receiverAccountId == null ? 43 : $receiverAccountId.hashCode());
        String $description = this.getDescription();
        result = result * 59 + ($description == null ? 43 : $description.hashCode());
        LocalDateTime $timestamp = this.getTimestamp();
        result = result * 59 + ($timestamp == null ? 43 : $timestamp.hashCode());
        String $status = this.getStatus();
        result = result * 59 + ($status == null ? 43 : $status.hashCode());
        return result;
    }

    public String toString() {
        return "TransactionDto(transactionId=" + this.getTransactionId() + ", transactionType=" + this.getTransactionType() + ", amount=" + this.getAmount() + ", senderAccountId=" + this.getSenderAccountId() + ", receiverAccountId=" + this.getReceiverAccountId() + ", description=" + this.getDescription() + ", timestamp=" + this.getTimestamp() + ", status=" + this.getStatus() + ")";
    }

    public TransactionDto(String transactionId, String transactionType, BigDecimal amount, String senderAccountId, String receiverAccountId, String description, LocalDateTime timestamp, String status) {
        this.transactionId = transactionId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.senderAccountId = senderAccountId;
        this.receiverAccountId = receiverAccountId;
        this.description = description;
        this.timestamp = timestamp;
        this.status = status;
    }
}

