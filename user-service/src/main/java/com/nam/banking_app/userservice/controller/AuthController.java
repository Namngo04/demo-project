/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.userservice.controller.AuthController
 *  com.nam.banking_app.userservice.dto.AuthResponse
 *  com.nam.banking_app.userservice.dto.LoginRequest
 *  com.nam.banking_app.userservice.dto.RegisterRequest
 *  com.nam.banking_app.userservice.dto.VerifyUserRequest
 *  com.nam.banking_app.userservice.service.AuthService
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 */
package com.nam.banking_app.userservice.controller;

import com.nam.banking_app.userservice.dto.AuthResponse;
import com.nam.banking_app.userservice.dto.LoginRequest;
import com.nam.banking_app.userservice.dto.RegisterRequest;
import com.nam.banking_app.userservice.dto.VerifyUserRequest;
import com.nam.banking_app.userservice.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/v1/auth"})
public class AuthController {
    private final AuthService authService;

    @PostMapping(value={"/register"})
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        String responseMessage = this.authService.register(request);
        return ResponseEntity.ok(((Object)responseMessage).toString());
    }

    @PostMapping(value={"/verify"})
    public ResponseEntity<String> verifyUser(@RequestBody VerifyUserRequest request) {
        this.authService.verifyUser(request.getUsername(), request.getOtp());
        return ResponseEntity.ok(((Object)"Account verified successfully! You can now login.").toString());
    }

    @PostMapping(value={"/login"})
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        AuthResponse authResponse = this.authService.login(request);
        return ResponseEntity.ok(authResponse);
    }

    public AuthController(AuthService authService) {
        this.authService = authService;
    }
}

