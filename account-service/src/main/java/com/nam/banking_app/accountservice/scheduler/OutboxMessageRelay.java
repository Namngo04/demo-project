/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.accountservice.model.OutboxMessage
 *  com.nam.banking_app.accountservice.repository.OutboxRepository
 *  com.nam.banking_app.accountservice.scheduler.OutboxMessageRelay
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.amqp.rabbit.core.RabbitTemplate
 *  org.springframework.scheduling.annotation.Scheduled
 *  org.springframework.stereotype.Component
 */
package com.nam.banking_app.accountservice.scheduler;

import com.nam.banking_app.accountservice.model.OutboxMessage;
import com.nam.banking_app.accountservice.repository.OutboxRepository;
import com.nam.banking_app.accountservice.service.OutboxMessageService;
import java.time.ZoneId;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OutboxMessageRelay {
    private static final Logger log = LoggerFactory.getLogger(OutboxMessageRelay.class);
    private final OutboxRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;
    private final OutboxMessageService outboxMessageService;
    private static final long MESSAGE_TTL_MS = 240000L;

    @Scheduled(fixedDelay=10000L)
    public void forwardMessages() {
        List<OutboxMessage> unsentMessages = this.outboxRepository.findByStatus("UNSENT");
        if (!unsentMessages.isEmpty()) {
            log.info(">>> OUTBOX RELAY: Found {} unsent messages.", unsentMessages.size());
        }
        for (OutboxMessage msg : unsentMessages) {
            long now = System.currentTimeMillis();
            long createdAtMillis = msg.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            long age = now - createdAtMillis;
            if (age > MESSAGE_TTL_MS) {
                log.warn(">>> Message {} is too old ({}ms). Discarding because Transaction timed out.", msg.getId(), age);
                this.outboxMessageService.markAsExpired(msg);
                continue;
            }
            try {
                this.rabbitTemplate.convertAndSend("banking_exchange", "transfer.result", msg.getPayload());
                this.outboxMessageService.markAsSent(msg);
                log.info(">>> OUTBOX RELAY: Successfully forwarded message {}", msg.getId());
            }
            catch (Exception e) {
                log.error(">>> OUTBOX RELAY: Failed to forward message {}.", msg.getId(), e);
                break;
            }
        }
    }

    public OutboxMessageRelay(OutboxRepository outboxRepository, RabbitTemplate rabbitTemplate, OutboxMessageService outboxMessageService) {
        this.outboxRepository = outboxRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.outboxMessageService = outboxMessageService;
    }
}
