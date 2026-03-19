/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.accountservice.dto.request.AccountDepositRequest
 */
package com.nam.banking_app.accountservice.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Objects;

@Setter
@Getter
public class AccountDepositRequest {
    private String accountId;
    private BigDecimal amount;
    private String source;

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof AccountDepositRequest other)) {
            return false;
        }
        if (!other.canEqual(this)) {
            return false;
        }
        String this$accountId = this.getAccountId();
        String other$accountId = other.getAccountId();
        if (!Objects.equals(this$accountId, other$accountId)) {
            return false;
        }
        BigDecimal this$amount = this.getAmount();
        BigDecimal other$amount = other.getAmount();
        if (!Objects.equals(this$amount, other$amount)) {
            return false;
        }
        String this$source = this.getSource();
        String other$source = other.getSource();
        return Objects.equals(this$source, other$source);
    }

    protected boolean canEqual(Object other) {
        return other instanceof AccountDepositRequest;
    }

    public int hashCode() {
        int result = 1;
        String $accountId = this.getAccountId();
        result = result * 59 + ($accountId == null ? 43 : $accountId.hashCode());
        BigDecimal $amount = this.getAmount();
        result = result * 59 + ($amount == null ? 43 : $amount.hashCode());
        String $source = this.getSource();
        result = result * 59 + ($source == null ? 43 : $source.hashCode());
        return result;
    }

    public String toString() {
        return "AccountDepositRequest(accountId=" + this.getAccountId() + ", amount=" + this.getAmount() + ", source=" + this.getSource() + ")";
    }
}

