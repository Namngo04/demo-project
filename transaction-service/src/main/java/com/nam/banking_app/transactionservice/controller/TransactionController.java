/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.transactionservice.controller.TransactionController
 *  com.nam.banking_app.transactionservice.dto.PageDto
 *  com.nam.banking_app.transactionservice.dto.TransactionDto
 *  com.nam.banking_app.transactionservice.dto.TransferRequest
 *  com.nam.banking_app.transactionservice.service.TransactionService
 *  org.springframework.data.domain.Page
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.nam.banking_app.transactionservice.controller;

import com.nam.banking_app.transactionservice.dto.PageDto;
import com.nam.banking_app.transactionservice.dto.TransactionDto;
import com.nam.banking_app.transactionservice.dto.TransferRequest;
import com.nam.banking_app.transactionservice.service.TransactionService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = {"/api/v1/transactions"})
public class TransactionController {
    private final TransactionService transactionService;

    @PostMapping(value = {"/transfer"})
    public ResponseEntity<String> transfer(@RequestBody TransferRequest request) {
        this.transactionService.initiateTransfer(request);
        return ResponseEntity.ok("Transaction initiated! Please check history for status.");
    }

    @GetMapping(value = {"/history/{accountId}"})
    public ResponseEntity<PageDto<TransactionDto>> getTransactionHistory(@PathVariable String accountId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        Page<TransactionDto> pageData = this.transactionService.getTransactionsForAccount(accountId, page, size);
        PageDto<TransactionDto> response = PageDto.<TransactionDto>builder()
            .content(pageData.getContent())
            .pageNumber(pageData.getNumber())
            .pageSize(pageData.getSize())
            .totalElements(pageData.getTotalElements())
            .totalPages(pageData.getTotalPages())
            .last(pageData.isLast())
            .build();
        return ResponseEntity.ok(response);
    }

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }
}
