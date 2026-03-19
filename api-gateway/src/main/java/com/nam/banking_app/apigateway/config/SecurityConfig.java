/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.apigateway.config.SecurityConfig
 *  org.springframework.context.annotation.Bean
 *  org.springframework.context.annotation.Configuration
 *  org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity
 *  org.springframework.security.config.web.server.ServerHttpSecurity
 *  org.springframework.security.config.web.server.ServerHttpSecurity$CsrfSpec
 *  org.springframework.security.config.web.server.ServerHttpSecurity$FormLoginSpec
 *  org.springframework.security.config.web.server.ServerHttpSecurity$HttpBasicSpec
 *  org.springframework.security.web.server.SecurityWebFilterChain
 */
package com.nam.banking_app.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http.csrf(ServerHttpSecurity.CsrfSpec::disable).formLogin(ServerHttpSecurity.FormLoginSpec::disable).httpBasic(ServerHttpSecurity.HttpBasicSpec::disable).authorizeExchange(exchange -> exchange.anyExchange().permitAll());
        return http.build();
    }
}

