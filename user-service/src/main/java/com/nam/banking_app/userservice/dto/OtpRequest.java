/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.userservice.dto.OtpRequest
 */
package com.nam.banking_app.userservice.dto;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

@Setter
@Getter
public class OtpRequest
implements Serializable {
    private String customerId;
    private String otpCode;
    private String otpType;

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof OtpRequest other)) {
            return false;
        }
        if (!other.canEqual(this)) {
            return false;
        }
        String this$customerId = this.getCustomerId();
        String other$customerId = other.getCustomerId();
        if (!Objects.equals(this$customerId, other$customerId)) {
            return false;
        }
        String this$otpCode = this.getOtpCode();
        String other$otpCode = other.getOtpCode();
        if (!Objects.equals(this$otpCode, other$otpCode)) {
            return false;
        }
        String this$otpType = this.getOtpType();
        String other$otpType = other.getOtpType();
        return Objects.equals(this$otpType, other$otpType);
    }

    protected boolean canEqual(Object other) {
        return other instanceof OtpRequest;
    }

    public int hashCode() {
        int result = 1;
        String $customerId = this.getCustomerId();
        result = result * 59 + ($customerId == null ? 43 : $customerId.hashCode());
        String $otpCode = this.getOtpCode();
        result = result * 59 + ($otpCode == null ? 43 : $otpCode.hashCode());
        String $otpType = this.getOtpType();
        result = result * 59 + ($otpType == null ? 43 : $otpType.hashCode());
        return result;
    }

    public String toString() {
        return "OtpRequest(customerId=" + this.getCustomerId() + ", otpCode=" + this.getOtpCode() + ", otpType=" + this.getOtpType() + ")";
    }

    public OtpRequest(String customerId, String otpCode, String otpType) {
        this.customerId = customerId;
        this.otpCode = otpCode;
        this.otpType = otpType;
    }

}

