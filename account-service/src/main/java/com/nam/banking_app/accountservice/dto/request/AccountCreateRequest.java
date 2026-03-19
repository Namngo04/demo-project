/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.accountservice.dto.request.AccountCreateRequest
 */
package com.nam.banking_app.accountservice.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class AccountCreateRequest {
    private String customerId;
    private String accountType;
    private BigDecimal initialDeposit;

}

