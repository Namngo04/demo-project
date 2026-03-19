package com.nam.banking_app.userservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data // <- Annotation quyền lực này thay thế cho Getter, Setter, toString, equals, và hashCode
@NoArgsConstructor // <- Tạo constructor rỗng (cần cho JPA)
@AllArgsConstructor // <- Tạo constructor với tất cả các tham số
@Entity
@Table(name="users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="user_id", unique = true, nullable = false)
    private String userId;

    private String username;
    private String email;
    private String password;

    @Column(name="first_name")
    private String firstName;

    @Column(name="last_name")
    private String lastName;

    @Column(name="phone_number")
    private String phoneNumber;

    private String role;
    private String status;

    @Column(name="verification_code")
    private String verificationCode;

    @Column(name="verification_expiration")
    private LocalDateTime verificationExpiration;

    @Column(name="otp_attempts")
    private int otpAttempts;
}