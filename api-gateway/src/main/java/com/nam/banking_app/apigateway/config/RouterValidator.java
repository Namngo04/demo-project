/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.apigateway.config.RouterValidator
 *  org.springframework.http.server.reactive.ServerHttpRequest
 *  org.springframework.stereotype.Component
 */
package com.nam.banking_app.apigateway.config;

import java.util.List;
import java.util.function.Predicate;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

@Component
public class RouterValidator {
    public static final List<String> openApiEndpoints = List.of("/api/v1/auth/register", "/api/v1/auth/login", "/api/v1/auth/verify", "/eureka");
    public Predicate<ServerHttpRequest> isSecured = request -> openApiEndpoints.stream().noneMatch(uri -> request.getURI().getPath().contains(uri));
}

