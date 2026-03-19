/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.transactionservice.dto.TransferResultMessage
 */
package com.nam.banking_app.transactionservice.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Setter
@Getter
public class TransferResultMessage {
    private String transactionId;
    private String status;
    private String reason;
    private String senderCustomerId;
    private String receiverCustomerId;

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof TransferResultMessage other)) {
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
        String this$status = this.getStatus();
        String other$status = other.getStatus();
        if (!Objects.equals(this$status, other$status)) {
            return false;
        }
        String this$reason = this.getReason();
        String other$reason = other.getReason();
        if (!Objects.equals(this$reason, other$reason)) {
            return false;
        }
        String this$senderCustomerId = this.getSenderCustomerId();
        String other$senderCustomerId = other.getSenderCustomerId();
        if (!Objects.equals(this$senderCustomerId, other$senderCustomerId)) {
            return false;
        }
        String this$receiverCustomerId = this.getReceiverCustomerId();
        String other$receiverCustomerId = other.getReceiverCustomerId();
        return Objects.equals(this$receiverCustomerId, other$receiverCustomerId);
    }

    protected boolean canEqual(Object other) {
        return other instanceof TransferResultMessage;
    }

    public int hashCode() {
        int result = 1;
        String $transactionId = this.getTransactionId();
        result = result * 59 + ($transactionId == null ? 43 : $transactionId.hashCode());
        String $status = this.getStatus();
        result = result * 59 + ($status == null ? 43 : $status.hashCode());
        String $reason = this.getReason();
        result = result * 59 + ($reason == null ? 43 : $reason.hashCode());
        String $senderCustomerId = this.getSenderCustomerId();
        result = result * 59 + ($senderCustomerId == null ? 43 : $senderCustomerId.hashCode());
        String $receiverCustomerId = this.getReceiverCustomerId();
        result = result * 59 + ($receiverCustomerId == null ? 43 : $receiverCustomerId.hashCode());
        return result;
    }

    public String toString() {
        return "TransferResultMessage(transactionId=" + this.getTransactionId() + ", status=" + this.getStatus() + ", reason=" + this.getReason() + ", senderCustomerId=" + this.getSenderCustomerId() + ", receiverCustomerId=" + this.getReceiverCustomerId() + ")";
    }

    public TransferResultMessage(String transactionId, String status, String reason, String senderCustomerId, String receiverCustomerId) {
        this.transactionId = transactionId;
        this.status = status;
        this.reason = reason;
        this.senderCustomerId = senderCustomerId;
        this.receiverCustomerId = receiverCustomerId;
    }
}

