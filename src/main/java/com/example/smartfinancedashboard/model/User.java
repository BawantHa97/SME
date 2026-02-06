/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/
package com.example.smartfinancedashboard.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    /**
     * Role is stored as a simple string like "ADMIN", "BANK", "SME"
     * Later if you want enums: @Enumerated(EnumType.STRING)
     */
    @Column(nullable = false)
    private String role;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "bank_id")
    private Long bankId;

    @Column(name = "branch_id")
    private Long branchId;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

}