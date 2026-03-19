/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.accountservice.dto.TransferResultMessage
 */
package com.nam.banking_app.accountservice.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class TransferResultMessage {
    private String senderCustomerId;
    private String receiverCustomerId;
    private String transactionId;
    private String status;
    private String reason;

    public TransferResultMessage(String transactionId) {
        this.transactionId = transactionId;
    }

}

