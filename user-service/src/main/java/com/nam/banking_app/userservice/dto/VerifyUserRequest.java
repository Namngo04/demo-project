/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.userservice.dto.VerifyUserRequest
 */
package com.nam.banking_app.userservice.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Setter
@Getter
public class VerifyUserRequest {
    private String username;
    private String otp;

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof VerifyUserRequest other)) {
            return false;
        }
        if (!other.canEqual(this)) {
            return false;
        }
        String this$username = this.getUsername();
        String other$username = other.getUsername();
        if (!Objects.equals(this$username, other$username)) {
            return false;
        }
        String this$otp = this.getOtp();
        String other$otp = other.getOtp();
        return Objects.equals(this$otp, other$otp);
    }

    protected boolean canEqual(Object other) {
        return other instanceof VerifyUserRequest;
    }

    public int hashCode() {
        int result = 1;
        String $username = this.getUsername();
        result = result * 59 + ($username == null ? 43 : $username.hashCode());
        String $otp = this.getOtp();
        result = result * 59 + ($otp == null ? 43 : $otp.hashCode());
        return result;
    }

    public String toString() {
        return "VerifyUserRequest(username=" + this.getUsername() + ", otp=" + this.getOtp() + ")";
    }
}

