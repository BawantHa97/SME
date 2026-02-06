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

@Entity
@Table(name = "banks")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bank {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String code;
    private String region;
    // ✅ Add these theme fields
    private String themeKey;
    private String primaryColor;
    private String secondaryColor;
    private String accentColor;

    @Column(name = "contact_email")
    private String contactEmail;

    @Column(name = "contact_number")
    private String contactNumber;

    // ✅ FIXED — use wrapper Boolean instead of primitive boolean
    @Column(name = "is_active")
    private Boolean active = true;

    @Column(name = "created_at")
    private String createdAt;
}