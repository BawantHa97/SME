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
@Getter
@Setter
@NoArgsConstructor        // ✅ Required for Hibernate
@AllArgsConstructor       // Optional: for builder/full-args constructor
@Builder
public class PolicySettings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double policyRate;
    private double savingsRate;
    private double reserveRatio;

    private LocalDateTime updatedAt = LocalDateTime.now();
}