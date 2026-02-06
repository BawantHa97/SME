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
@Table(name = "financial_metrics")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinancialMetrics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long smeId;
    private Double revenue;
    private Double expenses;
    private Double assets;
    private Double liabilities;
    private Double loanToAssetRatio;
}