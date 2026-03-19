/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.userservice.exception.ErrorDetails
 */
package com.nam.banking_app.userservice.exception;

import java.util.Date;

public record ErrorDetails(Date timestamp, String message, String details) {
}
