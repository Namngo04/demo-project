/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.notificationservice.client.UserClient
 *  com.nam.banking_app.notificationservice.dto.UserDto
 *  org.springframework.cloud.openfeign.FeignClient
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 */
package com.nam.banking_app.notificationservice.client;

import com.nam.banking_app.notificationservice.dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name="USER-SERVICE")
public interface UserClient {
    @GetMapping(value={"/api/v1/users/{id}"})
    UserDto getUserById(@PathVariable(value = "id") String var1);
}

