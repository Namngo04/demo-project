/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.transactionservice.dto.NotificationRequest
 */
package com.nam.banking_app.transactionservice.dto;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

@Setter
@Getter
public class NotificationRequest
implements Serializable {
    private String customerId;
    private String subject;
    private String messageBody;

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof NotificationRequest other)) {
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
        String this$subject = this.getSubject();
        String other$subject = other.getSubject();
        if (!Objects.equals(this$subject, other$subject)) {
            return false;
        }
        String this$messageBody = this.getMessageBody();
        String other$messageBody = other.getMessageBody();
        return Objects.equals(this$messageBody, other$messageBody);
    }

    protected boolean canEqual(Object other) {
        return other instanceof NotificationRequest;
    }

    public int hashCode() {
        int result = 1;
        String $customerId = this.getCustomerId();
        result = result * 59 + ($customerId == null ? 43 : $customerId.hashCode());
        String $subject = this.getSubject();
        result = result * 59 + ($subject == null ? 43 : $subject.hashCode());
        String $messageBody = this.getMessageBody();
        result = result * 59 + ($messageBody == null ? 43 : $messageBody.hashCode());
        return result;
    }

    public String toString() {
        return "NotificationRequest(customerId=" + this.getCustomerId() + ", subject=" + this.getSubject() + ", messageBody=" + this.getMessageBody() + ")";
    }

    public NotificationRequest(String customerId, String subject, String messageBody) {
        this.customerId = customerId;
        this.subject = subject;
        this.messageBody = messageBody;
    }

}

