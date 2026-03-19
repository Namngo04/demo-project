/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.userservice.dto.UserDto
 *  com.nam.banking_app.userservice.exception.ResourceNotFoundException
 *  com.nam.banking_app.userservice.model.User
 *  com.nam.banking_app.userservice.repository.UserRepository
 *  com.nam.banking_app.userservice.service.UserService
 *  com.nam.banking_app.userservice.service.impl.UserServiceImpl
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.nam.banking_app.userservice.service.impl;

import com.nam.banking_app.userservice.dto.UserDto;
import com.nam.banking_app.userservice.exception.ResourceNotFoundException;
import com.nam.banking_app.userservice.model.User;
import com.nam.banking_app.userservice.repository.UserRepository;
import com.nam.banking_app.userservice.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl
implements UserService {
    private final UserRepository userRepository;

    @Transactional(readOnly=true)
    public UserDto getUserById(String id) {
        User user = this.userRepository.findByUserId(id).orElseThrow(() -> new ResourceNotFoundException("User", "userId", id));
        return new UserDto(user.getUserId(), user.getUsername(), user.getEmail(), user.getPhoneNumber());
    }

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
}

