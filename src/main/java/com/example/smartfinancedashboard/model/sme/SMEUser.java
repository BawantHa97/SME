/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/
package com.example.smartfinancedashboard.model.sme;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

// imports omitted for brevity
@Entity
@Table(name = "sme_users", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class SMEUser {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private String name;

    @Column(nullable=false, unique=true)
    private String email;

    @Column(name="password_hash", nullable=false)
    private String passwordHash;

    @Column(nullable=false)
    private String role; // <— ADD THIS ("SME" by default when creating)
}