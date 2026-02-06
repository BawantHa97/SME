/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/

package com.example.smartfinancedashboard.controller.sme;

import com.example.smartfinancedashboard.model.sme.SMEBusiness;
import com.example.smartfinancedashboard.repository.sme.SMEAnalysisRepository;
import com.example.smartfinancedashboard.repository.sme.SMEBusinessRepository;
import com.example.smartfinancedashboard.service.AIService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/sme/analysis/chat")
@RequiredArgsConstructor
public class SMEChatController {

    private final SMEBusinessRepository businessRepo;
    private final SMEAnalysisRepository analysisRepo;
    private final AIService aiService;

    @PostMapping("/{businessId}")
    public ResponseEntity<?> chat(
            @PathVariable Long businessId,
            @RequestBody Map<String, String> body
    ) {
        String message = body.getOrDefault("message", "").trim();
        if (message.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Message is empty"));
        }

        SMEBusiness business = businessRepo.findById(businessId).orElse(null);
        if (business == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Business not found"));
        }

        StringBuilder ctx = new StringBuilder();
        ctx.append("Business name: ").append(business.getBusinessName()).append("\n")
                .append("Industry: ").append(business.getIndustry()).append("\n")
                .append("Employees: ").append(business.getEmployees()).append("\n")
                .append("Annual revenue (LKR): ").append(business.getAnnualRevenue()).append("\n")
                .append("Location: ").append(business.getLocation()).append("\n")
                .append("Relationship with bank: ").append(
                        business.getBankRelationship() == null ? "not specified" : business.getBankRelationship()
                ).append("\n");

        analysisRepo.findTopByBusiness_IdOrderByCreatedAtDesc(businessId).ifPresent(a -> {
            ctx.append("\nLatest AI readiness summary: ")
                    .append(a.getSummary() == null ? "" : a.getSummary())
                    .append("\nFinal score: ").append(a.getFinalScore());
        });

        String reply = aiService.chatBusinessTips(ctx.toString(), message);
        return ResponseEntity.ok(Map.of("reply", reply));
    }
}