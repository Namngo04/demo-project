/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.accountservice.client.TransactionServiceClient
 *  com.nam.banking_app.accountservice.dto.PageDto
 *  com.nam.banking_app.accountservice.dto.TransactionDto
 *  org.springframework.cloud.openfeign.FeignClient
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.RequestParam
 */
package com.nam.banking_app.accountservice.client;

import com.nam.banking_app.accountservice.dto.PageDto;
import com.nam.banking_app.accountservice.dto.TransactionDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name="transaction-service")
public interface TransactionServiceClient {
    @GetMapping(value={"/api/v1/transactions/history/{accountId}"})
    ResponseEntity<PageDto<TransactionDto>> getTransactionHistory(@PathVariable(value = "accountId") String var1, @RequestParam(value = "page") int var2, @RequestParam(value = "size") int var3);
}

