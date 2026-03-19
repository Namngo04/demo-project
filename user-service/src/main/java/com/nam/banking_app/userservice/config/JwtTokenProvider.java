/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.userservice.config.JwtTokenProvider
 *  com.nam.banking_app.userservice.model.User
 *  com.nam.banking_app.userservice.repository.UserRepository
 *  io.jsonwebtoken.Jwts
 *  io.jsonwebtoken.SignatureAlgorithm
 *  io.jsonwebtoken.security.Keys
 *  jakarta.annotation.PostConstruct
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.security.core.Authentication
 *  org.springframework.security.core.userdetails.User
 *  org.springframework.stereotype.Component
 */
package com.nam.banking_app.userservice.config;

import com.nam.banking_app.userservice.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenProvider {
    @Value(value="${jwt.secret}")
    private String jwtSecret;
    @Value(value="${jwt.expiration-ms}")
    private long jwtExpirationInMs;
    private Key key;
    private final UserRepository userRepository;

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(this.jwtSecret.getBytes());
    }

    public String generateToken(Authentication authentication) {
        User userPrincipal = (User)authentication.getPrincipal();
        String username = userPrincipal.getUsername();
        com.nam.banking_app.userservice.model.User appUser = this.userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found during token generation"));
        HashMap<String, Object> claims = new HashMap<>();
        claims.put("userId", String.valueOf(appUser.getUserId()));
        claims.put("roles", userPrincipal.getAuthorities());
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + this.jwtExpirationInMs);
        return Jwts.builder().setClaims(claims).setSubject(username).setIssuedAt(now).setExpiration(expiryDate).signWith(this.key, SignatureAlgorithm.HS512).compact();
    }

    public JwtTokenProvider(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
}

