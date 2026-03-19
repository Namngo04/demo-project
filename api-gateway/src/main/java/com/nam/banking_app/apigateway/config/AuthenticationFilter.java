/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.apigateway.config.AuthenticationFilter
 *  com.nam.banking_app.apigateway.config.AuthenticationFilter$Config
 *  com.nam.banking_app.apigateway.config.RouterValidator
 *  com.nam.banking_app.apigateway.util.JwtUtil
 *  io.jsonwebtoken.Claims
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.cloud.gateway.filter.GatewayFilter
 *  org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.http.server.reactive.ServerHttpRequest
 *  org.springframework.stereotype.Component
 */
package com.nam.banking_app.apigateway.config;

import com.nam.banking_app.apigateway.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationFilter
extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {
    private static final Logger log = LoggerFactory.getLogger(AuthenticationFilter.class);
    private final RouterValidator routerValidator;
    private final JwtUtil jwtUtil;

    public AuthenticationFilter(RouterValidator routerValidator, JwtUtil jwtUtil) {
        super(Config.class);
        this.routerValidator = routerValidator;
        this.jwtUtil = jwtUtil;
    }

    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            log.info(">>> [GATEWAY] Received request. Path: {}", request.getURI().getPath());
            if (this.routerValidator.isSecured.test(request)) {
                if (!request.getHeaders().containsKey("Authorization")) {
                    log.error(">>> Missing Authorization Header");
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete();
                }
                String authHeader = request.getHeaders().getFirst("Authorization");
                if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                    log.error(">>> Invalid Authorization Header format");
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete();
                }
                authHeader = authHeader.substring(7);
                try {
                    this.jwtUtil.validateToken(authHeader);
                    Claims claims = this.jwtUtil.getAllClaimsFromToken(authHeader);
                    String userId = String.valueOf(claims.get("userId"));
                    log.info(">>> Authorized! UserID: {}", userId);
                    ServerHttpRequest modifiedRequest = exchange.getRequest().mutate().header("X-User-Id", new String[]{userId}).build();
                    return chain.filter(exchange.mutate().request(modifiedRequest).build());
                }
                catch (Exception e) {
                    log.error(">>> Invalid Token: {}", e.getMessage());
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete();
                }
            }
            return chain.filter(exchange);
        };
    }

    // Minimal config class required by AbstractGatewayFilterFactory
    public static class Config {
        // put configuration properties here if needed in future
    }
}
