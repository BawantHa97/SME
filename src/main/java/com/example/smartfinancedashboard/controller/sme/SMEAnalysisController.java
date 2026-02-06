/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/

package com.example.smartfinancedashboard.controller.sme;

import com.example.smartfinancedashboard.model.sme.SMEAnalysis;
import com.example.smartfinancedashboard.model.sme.SMEBusiness;
import com.example.smartfinancedashboard.model.sme.SMEQuestionnaire;
import com.example.smartfinancedashboard.repository.sme.SMEAnalysisRepository;
import com.example.smartfinancedashboard.repository.sme.SMEBusinessRepository;
import com.example.smartfinancedashboard.repository.sme.SMEQuestionnaireRepository;
import com.example.smartfinancedashboard.service.AIService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/sme/analysis")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class SMEAnalysisController {

    private final SMEBusinessRepository smeBusinessRepository;
    private final SMEQuestionnaireRepository smeQuestionnaireRepository;
    private final SMEAnalysisRepository smeAnalysisRepository;
    private final AIService aiService;

    // POST /api/sme/analysis/generate/{businessId}
    @PostMapping("/generate/{businessId}")
    public ResponseEntity<?> generateAnalysis(@PathVariable Long businessId) {
        try {
            log.info("generateAnalysis for businessId={}", businessId);

            SMEBusiness business = smeBusinessRepository.findById(businessId)
                    .orElse(null);

            if (business == null) {
                return ResponseEntity.notFound().build();
            }

            List<SMEQuestionnaire> answers =
                    smeQuestionnaireRepository.findByBusinessId(businessId);

            JsonNode ai = aiService.analyzeBusiness(business, answers);

            SMEAnalysis analysis = SMEAnalysis.builder()
                    .business(business)
                    .createdAt(LocalDateTime.now())
                    .summary(ai.path("summary").asText(""))
                    .strengths(toJson(ai.get("strengths")))
                    .weaknesses(toJson(ai.get("weaknesses")))
                    .improvements(toJson(ai.get("improvements")))
                    .bankSuggestions(toJson(ai.get("bank_suggestions")))
                    .loanPlans(toJson(ai.get("loan_plans")))
                    .financialRatios(toJson(ai.get("financial_ratios")))
                    .managementAssessment(toJson(ai.get("management_assessment")))
                    .documentChecklist(toJson(ai.get("document_checklist")))
                    .finalScore(ai.path("final_score").isNumber() ? ai.get("final_score").asInt() : 0)
                    .rawJson(ai.toString())
                    .build();

            SMEAnalysis saved = smeAnalysisRepository.save(analysis);
            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            log.error("Error generating analysis", e);
            return ResponseEntity.status(500)
                    .body("AI analysis failed. Please ensure the AI server is running or try again later.");
        }
    }

    // ✅ GET /api/sme/analysis/{businessId}  (this matches your Network call)
    @GetMapping("/{businessId}")
    public ResponseEntity<?> getLatestAnalysis(@PathVariable Long businessId) {
        return smeAnalysisRepository.findTopByBusiness_IdOrderByCreatedAtDesc(businessId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private String toJson(JsonNode node) {
        if (node == null || node.isNull() || node.isMissingNode()) return "[]";
        return node.toString();
    }
}