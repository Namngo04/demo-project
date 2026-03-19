/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.userservice.model.OutboxMessage
 *  com.nam.banking_app.userservice.repository.OutboxRepository
 *  com.nam.banking_app.userservice.scheduler.OutboxMessageRelay
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.amqp.rabbit.core.RabbitTemplate
 *  org.springframework.context.annotation.Lazy
 *  org.springframework.scheduling.annotation.Scheduled
 *  org.springframework.stereotype.Component
 *  org.springframework.transaction.annotation.Transactional
 */
package com.nam.banking_app.userservice.scheduler;

import com.nam.banking_app.userservice.model.OutboxMessage;
import com.nam.banking_app.userservice.repository.OutboxRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxMessageRelay {
    private static final Logger log = LoggerFactory.getLogger(OutboxMessageRelay.class);
    private final OutboxRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;
    private final OutboxMessageRelay self;

    public OutboxMessageRelay(OutboxRepository outboxRepository, RabbitTemplate rabbitTemplate, @Lazy OutboxMessageRelay self) {
        this.outboxRepository = outboxRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.self = self;
    }

    @Scheduled(fixedDelay=10000L)
    public void forwardMessages() {
        List<OutboxMessage> unsentMessages = this.outboxRepository.findByStatus("UNSENT");
        if (!unsentMessages.isEmpty()) {
            log.info(">>> OUTBOX RELAY: Found {} unsent messages. Forwarding...", unsentMessages.size());
        }
        for (OutboxMessage msg : unsentMessages) {
            try {
                this.rabbitTemplate.convertAndSend("notification_exchange", "notification.request", msg.getPayload());
                this.self.markAsSent(msg);
                log.info(">>> OUTBOX RELAY: Successfully forwarded message {}", msg.getId());
            }
            catch (Exception e) {
                log.error(">>> OUTBOX RELAY: Failed to forward message {}. Will retry later.", msg.getId(), e);
                break;
            }
        }
    }

    @Transactional
    public void markAsSent(OutboxMessage message) {
        message.setStatus("SENT");
        this.outboxRepository.save(message);
    }
}
