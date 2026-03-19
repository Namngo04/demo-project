/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.core.JsonProcessingException
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  com.nam.banking_app.accountservice.client.TransactionServiceClient
 *  com.nam.banking_app.accountservice.dto.PageDto
 *  com.nam.banking_app.accountservice.dto.TransactionDto
 *  com.nam.banking_app.accountservice.dto.TransferMessage
 *  com.nam.banking_app.accountservice.dto.TransferResultMessage
 *  com.nam.banking_app.accountservice.dto.request.AccountCreateRequest
 *  com.nam.banking_app.accountservice.dto.request.AccountDepositRequest
 *  com.nam.banking_app.accountservice.dto.response.AccountResponse
 *  com.nam.banking_app.accountservice.model.Account
 *  com.nam.banking_app.accountservice.model.OutboxMessage
 *  com.nam.banking_app.accountservice.repository.AccountRepository
 *  com.nam.banking_app.accountservice.repository.OutboxRepository
 *  com.nam.banking_app.accountservice.service.AccountService
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.amqp.rabbit.annotation.RabbitListener
 *  org.springframework.http.ResponseEntity
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.nam.banking_app.accountservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nam.banking_app.accountservice.client.TransactionServiceClient;
import com.nam.banking_app.accountservice.dto.PageDto;
import com.nam.banking_app.accountservice.dto.TransactionDto;
import com.nam.banking_app.accountservice.dto.TransferMessage;
import com.nam.banking_app.accountservice.dto.TransferResultMessage;
import com.nam.banking_app.accountservice.dto.request.AccountCreateRequest;
import com.nam.banking_app.accountservice.dto.request.AccountDepositRequest;
import com.nam.banking_app.accountservice.dto.response.AccountResponse;
import com.nam.banking_app.accountservice.model.Account;
import com.nam.banking_app.accountservice.model.OutboxMessage;
import com.nam.banking_app.accountservice.repository.AccountRepository;
import com.nam.banking_app.accountservice.repository.OutboxRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {
    private static final Logger log = LoggerFactory.getLogger(AccountService.class);
    private final AccountRepository accountRepository;
    private final TransactionServiceClient transactionServiceClient;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public AccountResponse createAccount(AccountCreateRequest request) {
        Account account = new Account();
        account.setAccountId(UUID.randomUUID().toString());
        account.setCustomerId(request.getCustomerId());
        account.setAccountType(request.getAccountType());
        account.setBalance(request.getInitialDeposit());
        account.setStatus("ACTIVE");
        Account savedAccount = this.accountRepository.save(account);
        return this.mapEntityToResponse(savedAccount);
    }

    public AccountResponse getAccountForOwner(String accountId, String customerId) {
        this.validateAccountOwner(customerId, accountId);
        Account account = this.findAccountById(accountId);
        return this.mapEntityToResponse(account);
    }

    public List<AccountResponse> getAccountsByCustomerId(String customerId) {
        List<Account> accounts = this.accountRepository.findByCustomerId(customerId);
        return accounts.stream().map(this::mapEntityToResponse).collect(Collectors.toList());
    }

    @Transactional
    public AccountResponse deposit(AccountDepositRequest request, String customerId) {
        Account account = this.findAccountById(request.getAccountId());
        this.validateAccountOwner(customerId, request.getAccountId());
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0");
        }
        account.setBalance(account.getBalance().add(request.getAmount()));
        Account savedAccount = this.accountRepository.save(account);
        return this.mapEntityToResponse(savedAccount);
    }

    @RabbitListener(queues={"transfer_request_queue"})
    @Transactional
    public void processTransferMessage(TransferMessage message) {
        log.info(">>> SAGA: Received transfer request for Transaction ID: {}", message.getTransactionId());
        TransferResultMessage result = new TransferResultMessage(message.getTransactionId());
        try {
            this.executeTransfer(message.getSenderAccountId(), message.getReceiverAccountId(), message.getAmount());
            result.setStatus("SUCCESS");
            log.info(">>> SAGA: Transfer Success. Enriching result message with customer IDs...");
            try {
                Account sender = this.findAccountById(message.getSenderAccountId());
                Account receiver = this.findAccountById(message.getReceiverAccountId());
                result.setSenderCustomerId(sender.getCustomerId());
                result.setReceiverCustomerId(receiver.getCustomerId());
            }
            catch (Exception e) {
                log.warn("Could not retrieve customer IDs for notification purposes for transaction {}. This is not critical for the transaction itself.", message.getTransactionId(), e);
            }
        }
        catch (Exception e) {
            log.error(">>> SAGA: Transfer Failed. Reason: {}. Preparing result message for outbox...", e.getMessage());
            result.setStatus("FAILED");
            result.setReason(e.getMessage());
        }
        this.saveToOutbox(result);
    }

    @RabbitListener(queues={"transfer_rollback_queue"})
    @Transactional
    public void processRollbackMessage(TransferMessage message) {
        log.info(">>> SAGA ROLLBACK: Received rollback request for Transaction ID: {}", message.getTransactionId());
        try {
            this.compensateTransfer(message.getReceiverAccountId(), message.getSenderAccountId(), message.getAmount());
            log.info(">>> SAGA ROLLBACK: Successfully refunded transaction {}", message.getTransactionId());
        }
        catch (Exception e) {
            log.error(">>> SAGA ROLLBACK FAILED: CRITICAL! Could not refund transaction {}. Reason: {}. Manual intervention required.", message.getTransactionId(), e.getMessage());
        }
    }

    public PageDto<TransactionDto> getAccountHistory(String customerId, String accountId, int page, int size) {
        this.validateAccountOwner(customerId, accountId);
        log.info("Requesting history for account {} from Transaction-Service", accountId);
        ResponseEntity<PageDto<TransactionDto>> response = this.transactionServiceClient.getTransactionHistory(accountId, page, size);
        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new RuntimeException("Could not retrieve transaction history.");
        }
        return response.getBody();
    }

    private void executeTransfer(String senderId, String receiverId, BigDecimal amount) {
        Account sender = this.findAccountById(senderId);
        Account receiver = this.findAccountById(receiverId);
        if (sender.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds");
        }
        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));
        this.accountRepository.saveAll(List.of(sender, receiver));
    }

    private void compensateTransfer(String receiverId, String senderId, BigDecimal amount) {
        Account receiver = this.findAccountById(receiverId);
        Account sender = this.findAccountById(senderId);
        receiver.setBalance(receiver.getBalance().subtract(amount));
        sender.setBalance(sender.getBalance().add(amount));
        this.accountRepository.saveAll(List.of(receiver, sender));
    }

    private void saveToOutbox(TransferResultMessage result) {
        try {
            OutboxMessage outboxMessage = new OutboxMessage();
            outboxMessage.setAggregateType("TRANSACTION");
            outboxMessage.setAggregateId(result.getTransactionId());
            outboxMessage.setMessageType("TRANSFER_RESULT");
            outboxMessage.setPayload(this.objectMapper.writeValueAsString(result));
            this.outboxRepository.save(outboxMessage);
            log.info(">>> SAGA: Successfully saved message to outbox for transaction {}", result.getTransactionId());
        }
        catch (JsonProcessingException e) {
            log.error(">>> SAGA: CRITICAL - Could not serialize message for outbox. Rolling back.", e);
            throw new RuntimeException("Failed to serialize outbox message", e);
        }
    }

    private void validateAccountOwner(String customerId, String accountId) {
        Account account = this.findAccountById(accountId);
        if (!account.getCustomerId().equals(customerId)) {
            throw new RuntimeException("Access Denied: You do not own this account.");
        }
    }

    private Account findAccountById(String accountId) {
        return this.accountRepository.findByAccountId(accountId).orElseThrow(() -> new RuntimeException("Account not found with id: " + accountId));
    }

    private AccountResponse mapEntityToResponse(Account account) {
        AccountResponse response = new AccountResponse();
        response.setAccountId(account.getAccountId());
        response.setCustomerId(account.getCustomerId());
        response.setAccountType(account.getAccountType());
        response.setBalance(account.getBalance());
        response.setStatus(account.getStatus());
        response.setCreatedAt(account.getCreatedAt());
        return response;
    }

    public AccountService(AccountRepository accountRepository, TransactionServiceClient transactionServiceClient, OutboxRepository outboxRepository, ObjectMapper objectMapper) {
        this.accountRepository = accountRepository;
        this.transactionServiceClient = transactionServiceClient;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }
}

