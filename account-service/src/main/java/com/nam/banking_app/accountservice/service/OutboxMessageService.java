package com.nam.banking_app.accountservice.service;

import com.nam.banking_app.accountservice.model.OutboxMessage;
import com.nam.banking_app.accountservice.repository.OutboxRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OutboxMessageService {
    private final OutboxRepository outboxRepository;

    public OutboxMessageService(OutboxRepository outboxRepository) {
        this.outboxRepository = outboxRepository;
    }

    @Transactional
    public void markAsSent(OutboxMessage message) {
        message.setStatus("SENT");
        this.outboxRepository.save(message);
    }

    @Transactional
    public void markAsExpired(OutboxMessage message) {
        message.setStatus("FAILED");
        this.outboxRepository.save(message);
    }
}
