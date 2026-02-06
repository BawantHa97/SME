/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/
package com.example.smartfinancedashboard.model.sme;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "sme_analysis")
public class SMEAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Which business this analysis belongs to
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "business_id",
            referencedColumnName = "id",
            foreignKey = @ForeignKey(name = "fk_analysis_business")
    )
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private SMEBusiness business;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    private LocalDateTime generatedAt;

    // --- MAIN SECTIONS (simple text or JSON-as-text) ---
    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String strengths;

    @Column(columnDefinition = "TEXT")
    private String weaknesses;

    @Column(columnDefinition = "TEXT")
    private String improvements;

    @Column(name = "bank_suggestions", columnDefinition = "TEXT")
    private String bankSuggestions;

    @Column(name = "loan_plans", columnDefinition = "TEXT")
    private String loanPlans;

    // --- ADVANCED JSON SECTIONS (stored as TEXT) ---
    @Column(name = "financial_ratios", columnDefinition = "TEXT")
    private String financialRatios;

    @Column(name = "management_assessment", columnDefinition = "TEXT")
    private String managementAssessment;

    @Column(name = "document_checklist", columnDefinition = "TEXT")
    private String documentChecklist;

    private Integer finalScore;

    @Column(name = "raw_json", columnDefinition = "TEXT")
    private String rawJson;
}