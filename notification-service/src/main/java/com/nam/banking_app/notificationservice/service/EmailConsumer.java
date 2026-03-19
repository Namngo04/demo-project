/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  com.nam.banking_app.notificationservice.client.UserClient
 *  com.nam.banking_app.notificationservice.dto.NotificationRequest
 *  com.nam.banking_app.notificationservice.dto.OtpRequest
 *  com.nam.banking_app.notificationservice.dto.UserDto
 *  com.nam.banking_app.notificationservice.service.EmailConsumer
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.amqp.rabbit.annotation.RabbitListener
 *  org.springframework.mail.SimpleMailMessage
 *  org.springframework.mail.javamail.JavaMailSender
 *  org.springframework.stereotype.Service
 */
package com.nam.banking_app.notificationservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nam.banking_app.notificationservice.client.UserClient;
import com.nam.banking_app.notificationservice.dto.NotificationRequest;
import com.nam.banking_app.notificationservice.dto.OtpRequest;
import com.nam.banking_app.notificationservice.dto.UserDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailConsumer {
    private static final Logger log = LoggerFactory.getLogger(EmailConsumer.class);
    private final JavaMailSender emailSender;
    private final UserClient userClient;
    private final ObjectMapper objectMapper;

    @RabbitListener(queues={"notification_transaction_queue"})
    public void handleTransactionNotification(NotificationRequest request) {
        log.info("--------------------------------------------------");
        log.info("📩 Received TRANSACTION notification request for Customer ID: {}", request.getCustomerId());
        this.processAndSendEmail(request.getCustomerId(), request.getSubject(), request.getMessageBody());
        log.info("--------------------------------------------------");
    }

    @RabbitListener(queues={"notification_otp_queue"})
    public void handleOtpRequest(String jsonPayload) {
        log.info("--------------------------------------------------");
        log.info("🔐 Received OTP request payload: {}", jsonPayload);
        try {
            OtpRequest request = this.objectMapper.readValue(jsonPayload, OtpRequest.class);
            // English notification messages
            String subject = "Account registration verification code";
            String messageBody = "Your verification code is: " + request.getOtpCode() + ". This code is valid for 10 minutes.";
            this.processAndSendEmail(request.getCustomerId(), subject, messageBody);
        }
        catch (Exception e) {
            log.error("❌ CRITICAL: Failed to parse or process OTP request payload. Error: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to process OTP request", e);
        }
        log.info("--------------------------------------------------");
    }

    private void processAndSendEmail(String customerId, String subject, String body) {
        try {
            log.info("🔍 Calling User Service to fetch email for ID: {}", customerId);
            UserDto user = this.userClient.getUserById(customerId);
            if (user == null || user.getEmail() == null || user.getEmail().isEmpty()) {
                log.warn("⚠️ Cannot send email. User {} not found or has no email address.", customerId);
                return;
            }
            log.info("✅ Found email from User Service: {}", user.getEmail());
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject(subject);
            message.setText(body);
            this.emailSender.send(message);
            log.info("🚀 Email sent successfully to: {}", user.getEmail());
        }
        catch (Exception e) {
            log.error("❌ CRITICAL: Failed to process notification for customerId: {}. Error: {}", customerId, e.getMessage(), e);
            throw new RuntimeException("Failed to process notification", e);
        }
    }

    public EmailConsumer(JavaMailSender emailSender, UserClient userClient, ObjectMapper objectMapper) {
        this.emailSender = emailSender;
        this.userClient = userClient;
        this.objectMapper = objectMapper;
    }
}