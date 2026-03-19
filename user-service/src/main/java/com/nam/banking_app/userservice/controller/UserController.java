/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.userservice.controller.UserController
 *  com.nam.banking_app.userservice.dto.UserDto
 *  com.nam.banking_app.userservice.service.UserService
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 */
package com.nam.banking_app.userservice.controller;

import com.nam.banking_app.userservice.dto.UserDto;
import com.nam.banking_app.userservice.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/v1/users"})
public class UserController {
    private final UserService userService;

    @GetMapping(value={"/{id}"})
    public ResponseEntity<UserDto> getUserById(@PathVariable String id) {
        UserDto userDto = this.userService.getUserById(id);
        return ResponseEntity.ok(userDto);
    }

    public UserController(UserService userService) {
        this.userService = userService;
    }
}

