/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.core.JsonProcessingException
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  com.nam.banking_app.userservice.config.JwtTokenProvider
 *  com.nam.banking_app.userservice.dto.AuthResponse
 *  com.nam.banking_app.userservice.dto.LoginRequest
 *  com.nam.banking_app.userservice.dto.OtpRequest
 *  com.nam.banking_app.userservice.dto.RegisterRequest
 *  com.nam.banking_app.userservice.exception.InvalidOtpException
 *  com.nam.banking_app.userservice.exception.ResourceNotFoundException
 *  com.nam.banking_app.userservice.exception.UsernameAlreadyExistsException
 *  com.nam.banking_app.userservice.model.OutboxMessage
 *  com.nam.banking_app.userservice.model.User
 *  com.nam.banking_app.userservice.repository.OutboxRepository
 *  com.nam.banking_app.userservice.repository.UserRepository
 *  com.nam.banking_app.userservice.service.AuthService
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.security.authentication.AuthenticationManager
 *  org.springframework.security.authentication.UsernamePasswordAuthenticationToken
 *  org.springframework.security.core.Authentication
 *  org.springframework.security.core.context.SecurityContextHolder
 *  org.springframework.security.crypto.password.PasswordEncoder
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.nam.banking_app.userservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nam.banking_app.userservice.config.JwtTokenProvider;
import com.nam.banking_app.userservice.dto.AuthResponse;
import com.nam.banking_app.userservice.dto.LoginRequest;
import com.nam.banking_app.userservice.dto.OtpRequest;
import com.nam.banking_app.userservice.dto.RegisterRequest;
import com.nam.banking_app.userservice.exception.InvalidOtpException;
import com.nam.banking_app.userservice.exception.ResourceNotFoundException;
import com.nam.banking_app.userservice.exception.UsernameAlreadyExistsException;
import com.nam.banking_app.userservice.model.OutboxMessage;
import com.nam.banking_app.userservice.model.User;
import com.nam.banking_app.userservice.repository.OutboxRepository;
import com.nam.banking_app.userservice.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public String register(RegisterRequest request) {
        if (this.userRepository.existsByUsername(request.getUsername())) {
            throw new UsernameAlreadyExistsException("Username '" + request.getUsername() + "' is already taken.");
        }
        if (this.userRepository.existsByEmail(request.getEmail())) {
            throw new UsernameAlreadyExistsException("Email '" + request.getEmail() + "' is already registered.");
        }
        User user = new User();
        user.setUserId(UUID.randomUUID().toString());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPassword(this.passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setRole("USER");
        user.setStatus("PENDING_VERIFICATION");
        String otp = String.format("%06d", new Random().nextInt(1000000));
        user.setVerificationCode(otp);
        user.setVerificationExpiration(LocalDateTime.now().plusMinutes(10L));
        user.setOtpAttempts(0);
        User savedUser = this.userRepository.save(user);
        log.info("User {} created with userId {}. Status: PENDING_VERIFICATION", savedUser.getUsername(), savedUser.getUserId());
        OtpRequest otpRequest = new OtpRequest(savedUser.getUserId(), otp, "REGISTRATION");
        this.saveToOutbox(savedUser.getUserId(), "notification.otp.request", otpRequest);
        return "User registered successfully! Please check your email for the verification OTP.";
    }

    @Transactional
    public void verifyUser(String username, String otp) {
        User user = this.userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        if (!"PENDING_VERIFICATION".equals(user.getStatus())) {
            throw new InvalidOtpException("This account has already been verified.");
        }
        if (user.getVerificationExpiration().isBefore(LocalDateTime.now())) {
            throw new InvalidOtpException("OTP has expired. Please request a new one.");
        }
        if (!user.getVerificationCode().equals(otp)) {
            user.setOtpAttempts(user.getOtpAttempts() + 1);
            this.userRepository.save(user);
            throw new InvalidOtpException("The provided OTP is incorrect.");
        }
        user.setStatus("ACTIVE");
        user.setVerificationCode(null);
        user.setVerificationExpiration(null);
        user.setOtpAttempts(0);
        this.userRepository.save(user);
        log.info("User {} has been successfully verified and is now ACTIVE.", username);
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = this.authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = this.jwtTokenProvider.generateToken(authentication);
        return new AuthResponse(jwt);
    }

    private void saveToOutbox(String aggregateId, String messageType, Object payload) {
        try {
            OutboxMessage outboxMessage = new OutboxMessage();
            outboxMessage.setAggregateType("NOTIFICATION");
            outboxMessage.setAggregateId(aggregateId);
            outboxMessage.setMessageType(messageType);
            outboxMessage.setPayload(this.objectMapper.writeValueAsString(payload));
            this.outboxRepository.save(outboxMessage);
            log.info(">>> Successfully saved message to outbox. Type: {}, AggregateId: {}", messageType, aggregateId);
        }
        catch (JsonProcessingException e) {
            log.error(">>> CRITICAL - Could not serialize message for outbox. Rolling back. Type: {}, AggregateId: {}", messageType, aggregateId, e);
            throw new RuntimeException("Failed to serialize outbox message", e);
        }
    }

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtTokenProvider jwtTokenProvider, OutboxRepository outboxRepository, ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }
}

