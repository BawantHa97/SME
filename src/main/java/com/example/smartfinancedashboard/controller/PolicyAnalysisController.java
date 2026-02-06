/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/
package com.example.smartfinancedashboard.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.time.LocalDate;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/api/admin/analyze")
public class PolicyAnalysisController {

    @GetMapping
    public ResponseEntity<?> analyzePolicy() {
        // Simulate retrieved data — later we'll query DB
        double smeGrowth = new Random().nextDouble(5) + 1;  // 1–6 %
        double loanDefaultRate = new Random().nextDouble(5); // 0–5 %
        double inflation = new Random().nextDouble(4) + 3;  // 3–7 %

        // Rule-based “AI” logic
        double suggestedPolicyRate;
        String summary;

        if (smeGrowth < 2 && loanDefaultRate < 3) {
            suggestedPolicyRate = 8.5 + 0.25;
            summary = "Economy cooling; slight rate increase recommended.";
        } else if (smeGrowth > 4 && loanDefaultRate > 4) {
            suggestedPolicyRate = 8.5 - 0.25;
            summary = "High SME activity but defaults rising; ease policy slightly.";
        } else {
            suggestedPolicyRate = 8.5;
            summary = "Stable conditions; maintain current rate.";
        }

        Map<String, Object> result = Map.of(
                "timestamp", LocalDate.now(),
                "smeGrowth", smeGrowth,
                "loanDefaultRate", loanDefaultRate,
                "inflation", inflation,
                "currentPolicyRate", 8.5,
                "suggestedPolicyRate", suggestedPolicyRate,
                "analysisSummary", summary
        );

        return ResponseEntity.ok(result);
    }
}