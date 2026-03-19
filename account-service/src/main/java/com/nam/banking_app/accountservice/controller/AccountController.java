/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.accountservice.controller.AccountController
 *  com.nam.banking_app.accountservice.dto.PageDto
 *  com.nam.banking_app.accountservice.dto.TransactionDto
 *  com.nam.banking_app.accountservice.dto.request.AccountCreateRequest
 *  com.nam.banking_app.accountservice.dto.request.AccountDepositRequest
 *  com.nam.banking_app.accountservice.dto.response.AccountResponse
 *  com.nam.banking_app.accountservice.service.AccountService
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.ResponseStatus
 *  org.springframework.web.bind.annotation.RestController
 */
package com.nam.banking_app.accountservice.controller;

import com.nam.banking_app.accountservice.dto.PageDto;
import com.nam.banking_app.accountservice.dto.TransactionDto;
import com.nam.banking_app.accountservice.dto.request.AccountCreateRequest;
import com.nam.banking_app.accountservice.dto.request.AccountDepositRequest;
import com.nam.banking_app.accountservice.dto.response.AccountResponse;
import com.nam.banking_app.accountservice.service.AccountService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/v1/accounts"})
public class AccountController {
    private final AccountService accountService;

    @PostMapping
    @ResponseStatus(value=HttpStatus.CREATED)
    public AccountResponse createAccount(@RequestBody AccountCreateRequest request) {
        return this.accountService.createAccount(request);
    }

    @GetMapping
    public List<AccountResponse> getCurrentUserAccounts(@RequestHeader(value="X-User-Id") String customerId) {
        return this.accountService.getAccountsByCustomerId(customerId);
    }

    @PostMapping(value={"/deposit"})
    public AccountResponse deposit(@RequestBody AccountDepositRequest request, @RequestHeader(value="X-User-Id") String customerId) {
        return this.accountService.deposit(request, customerId);
    }

    @GetMapping(value={"/{accountId}"})
    public AccountResponse getAccount(@PathVariable String accountId, @RequestHeader(value="X-User-Id") String customerId) {
        return this.accountService.getAccountForOwner(accountId, customerId);
    }

    @GetMapping(value={"/history/{accountId}"})
    public ResponseEntity<PageDto<TransactionDto>> getAccountHistory(@PathVariable String accountId, @RequestHeader(value="X-User-Id") String customerId, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        PageDto<TransactionDto> history = this.accountService.getAccountHistory(customerId, accountId, page, size);
        return ResponseEntity.ok(history);
    }

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }
}
