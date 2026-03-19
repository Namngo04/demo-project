/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.transactionservice.dto.TransferRequest
 */
package com.nam.banking_app.transactionservice.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Objects;

@Setter
@Getter
public class TransferRequest {
    private String senderAccountId;
    private String receiverAccountId;
    private BigDecimal amount;

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof TransferRequest other)) {
            return false;
        }
        if (!other.canEqual(this)) {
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
        BigDecimal this$amount = this.getAmount();
        BigDecimal other$amount = other.getAmount();
        return Objects.equals(this$amount, other$amount);
    }

    protected boolean canEqual(Object other) {
        return other instanceof TransferRequest;
    }

    public int hashCode() {
        int result = 1;
        String $senderAccountId = this.getSenderAccountId();
        result = result * 59 + ($senderAccountId == null ? 43 : $senderAccountId.hashCode());
        String $receiverAccountId = this.getReceiverAccountId();
        result = result * 59 + ($receiverAccountId == null ? 43 : $receiverAccountId.hashCode());
        BigDecimal $amount = this.getAmount();
        result = result * 59 + ($amount == null ? 43 : $amount.hashCode());
        return result;
    }

    public String toString() {
        return "TransferRequest(senderAccountId=" + this.getSenderAccountId() + ", receiverAccountId=" + this.getReceiverAccountId() + ", amount=" + this.getAmount() + ")";
    }
}

