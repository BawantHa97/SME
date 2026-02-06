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
@Table(name = "loan_applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long smeId;
    private Long bankId;
    @ManyToOne
    @JoinColumn(name = "branch_id")
    private Branch branch;
    private Double amount;
    private String purpose;
    private String status; // PENDING, APPROVED, REJECTED
    private Double aiScore;
    private String createdAt;
}