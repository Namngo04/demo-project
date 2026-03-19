/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.notificationservice.dto.UserDto
 */
package com.nam.banking_app.notificationservice.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Setter
@Getter
public class UserDto {
    private String id;
    private String username;
    private String email;
    private String phoneNumber;

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof UserDto other)) {
            return false;
        }
        if (!other.canEqual(this)) {
            return false;
        }
        String this$id = this.getId();
        String other$id = other.getId();
        if (!Objects.equals(this$id, other$id)) {
            return false;
        }
        String this$username = this.getUsername();
        String other$username = other.getUsername();
        if (!Objects.equals(this$username, other$username)) {
            return false;
        }
        String this$email = this.getEmail();
        String other$email = other.getEmail();
        if (!Objects.equals(this$email, other$email)) {
            return false;
        }
        String this$phoneNumber = this.getPhoneNumber();
        String other$phoneNumber = other.getPhoneNumber();
        return Objects.equals(this$phoneNumber, other$phoneNumber);
    }

    protected boolean canEqual(Object other) {
        return other instanceof UserDto;
    }

    public int hashCode() {
        int result = 1;
        String $id = this.getId();
        result = result * 59 + ($id == null ? 43 : $id.hashCode());
        String $username = this.getUsername();
        result = result * 59 + ($username == null ? 43 : $username.hashCode());
        String $email = this.getEmail();
        result = result * 59 + ($email == null ? 43 : $email.hashCode());
        String $phoneNumber = this.getPhoneNumber();
        result = result * 59 + ($phoneNumber == null ? 43 : $phoneNumber.hashCode());
        return result;
    }

    public String toString() {
        return "UserDto(id=" + this.getId() + ", username=" + this.getUsername() + ", email=" + this.getEmail() + ", phoneNumber=" + this.getPhoneNumber() + ")";
    }

    public UserDto(String id, String username, String email, String phoneNumber) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }
}

