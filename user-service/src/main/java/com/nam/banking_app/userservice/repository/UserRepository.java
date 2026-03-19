/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.nam.banking_app.userservice.model.User
 *  com.nam.banking_app.userservice.repository.UserRepository
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.nam.banking_app.userservice.repository;

import com.nam.banking_app.userservice.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository
extends JpaRepository<User, Long> {
    Optional<User> findByUserId(String var1);

    Optional<User> findByUsername(String var1);

    boolean existsByUsername(String var1);

    boolean existsByEmail(String var1);
}

