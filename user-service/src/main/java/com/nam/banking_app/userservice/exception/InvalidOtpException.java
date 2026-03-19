/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.userservice.exception.InvalidOtpException
 *  org.springframework.http.HttpStatus
 *  org.springframework.web.bind.annotation.ResponseStatus
 */
package com.nam.banking_app.userservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.Serial;

@ResponseStatus(value=HttpStatus.BAD_REQUEST)
public class InvalidOtpException
extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 3L;

    public InvalidOtpException(String message) {
        super(message);
    }
}

