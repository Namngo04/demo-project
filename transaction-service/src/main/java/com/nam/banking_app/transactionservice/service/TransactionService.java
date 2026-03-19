/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.transactionservice.dto.NotificationRequest
 *  com.nam.banking_app.transactionservice.dto.TransactionDto
 *  com.nam.banking_app.transactionservice.dto.TransferMessage
 *  com.nam.banking_app.transactionservice.dto.TransferRequest
 *  com.nam.banking_app.transactionservice.dto.TransferResultMessage
 *  com.nam.banking_app.transactionservice.model.Transaction
 *  com.nam.banking_app.transactionservice.repository.TransactionRepository
 *  com.nam.banking_app.transactionservice.service.TransactionService
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.amqp.rabbit.annotation.RabbitListener
 *  org.springframework.amqp.rabbit.core.RabbitTemplate
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.PageRequest
 *  org.springframework.data.domain.Pageable
 *  org.springframework.data.domain.Sort
 *  org.springframework.scheduling.annotation.Scheduled
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.nam.banking_app.transactionservice.service;

import com.nam.banking_app.transactionservice.dto.NotificationRequest;
import com.nam.banking_app.transactionservice.dto.TransactionDto;
import com.nam.banking_app.transactionservice.dto.TransferMessage;
import com.nam.banking_app.transactionservice.dto.TransferRequest;
import com.nam.banking_app.transactionservice.dto.TransferResultMessage;
import com.nam.banking_app.transactionservice.model.Transaction;
import com.nam.banking_app.transactionservice.repository.TransactionRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {
    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);
    private final TransactionRepository transactionRepository;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public void initiateTransfer(TransferRequest request) {
        // construct Transaction via setters to avoid builder mismatch from decompiled code
        Transaction transaction = new Transaction();
        transaction.setTransactionId(UUID.randomUUID().toString());
        transaction.setSenderAccountId(request.getSenderAccountId());
        transaction.setReceiverAccountId(request.getReceiverAccountId());
        transaction.setAmount(request.getAmount());
        transaction.setTransactionType("TRANSFER");
        transaction.setStatus("PENDING");
        transaction.setDescription("Processing transfer...");
        transaction.setTimestamp(LocalDateTime.now());
        this.transactionRepository.save(transaction);
        log.info("Transaction {} created (PENDING). Sending to RabbitMQ...", transaction.getTransactionId());
        TransferMessage message = new TransferMessage(transaction.getTransactionId(), request.getSenderAccountId(), request.getReceiverAccountId(), request.getAmount());
        this.rabbitTemplate.convertAndSend("banking_exchange", "transfer.request", message);
    }

    @RabbitListener(queues={"transfer_result_queue"})
    @Transactional
    public void handleTransferResult(TransferResultMessage result) {
        log.info("Received result for Transaction {}: {}", result.getTransactionId(), result.getStatus());
        Transaction transaction = this.transactionRepository.findByTransactionId(result.getTransactionId()).orElse(null);
        if (transaction != null && "PENDING".equals(transaction.getStatus())) {
            if ("SUCCESS".equals(result.getStatus())) {
                transaction.setStatus("SUCCESS");
                transaction.setDescription("Transfer completed successfully.");
                this.transactionRepository.save(transaction);
                log.info("Transaction {} SUCCESS. Sending notification requests...", transaction.getTransactionId());
                try {
                    String senderBody = String.format("Tài khoản %s của bạn đã trừ thành công %s VND.", transaction.getSenderAccountId(), transaction.getAmount());
                    NotificationRequest senderNotification = new NotificationRequest(result.getSenderCustomerId(), "Giao dịch chuyển tiền thành công", senderBody);
                    String receiverBody = String.format("Tài khoản %s của bạn đã được cộng %s VND.", transaction.getReceiverAccountId(), transaction.getAmount());
                    NotificationRequest receiverNotification = new NotificationRequest(result.getReceiverCustomerId(), "Bạn vừa nhận được tiền", receiverBody);
                    this.rabbitTemplate.convertAndSend("notification_exchange", "notification.request", senderNotification);
                    this.rabbitTemplate.convertAndSend("notification_exchange", "notification.request", receiverNotification);
                }
                catch (Exception e) {
                    log.error("CRITICAL: Transaction {} was successful, but failed to send notification request.", transaction.getTransactionId(), e);
                }
            } else {
                transaction.setStatus("FAILED");
                transaction.setDescription("Failed: " + result.getReason());
                this.transactionRepository.save(transaction);
            }
        }
    }

    @Scheduled(fixedRate=60000L)
    @Transactional
    public void checkStuckTransactions() {
        LocalDateTime timeoutLimit = LocalDateTime.now().minusMinutes(5L);
        List<Transaction> stuckTransactions = this.transactionRepository.findByStatusAndTimestampBefore("PENDING", timeoutLimit);
        if (!stuckTransactions.isEmpty()) {
            log.warn(">>> SCHEDULER: Found {} stuck transactions. Initiating ROLLBACK.", stuckTransactions.size());
            for (Transaction tx : stuckTransactions) {
                tx.setStatus("FAILED");
                tx.setDescription("Transaction timed out. Rollback initiated.");
                this.transactionRepository.save(tx);
                TransferMessage rollbackMsg = new TransferMessage(tx.getTransactionId(), tx.getSenderAccountId(), tx.getReceiverAccountId(), tx.getAmount());
                this.rabbitTemplate.convertAndSend("banking_exchange", "transfer.rollback", rollbackMsg);
                log.info(">>> Sent ROLLBACK command for transaction: {}", tx.getTransactionId());
            }
        }
    }

    public Page<TransactionDto> getTransactionsForAccount(String accountId, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        Page<Transaction> transactionPage = this.transactionRepository.findBySenderAccountIdOrReceiverAccountId(accountId, accountId, pageable);
        return transactionPage.map(this::convertToDto);
    }

    private TransactionDto convertToDto(Transaction transaction) {
        TransactionDto dto = new TransactionDto();
        dto.setTransactionId(transaction.getTransactionId());
        dto.setTransactionType(transaction.getTransactionType());
        dto.setAmount(transaction.getAmount());
        dto.setSenderAccountId(transaction.getSenderAccountId());
        dto.setReceiverAccountId(transaction.getReceiverAccountId());
        dto.setDescription(transaction.getDescription());
        dto.setTimestamp(transaction.getTimestamp());
        dto.setStatus(transaction.getStatus());
        return dto;
    }

    public TransactionService(TransactionRepository transactionRepository, RabbitTemplate rabbitTemplate) {
        this.transactionRepository = transactionRepository;
        this.rabbitTemplate = rabbitTemplate;
    }
}

