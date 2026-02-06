/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/

package com.example.smartfinancedashboard.controller.sme;

import com.example.smartfinancedashboard.model.sme.SMEQuestionnaire;
import com.example.smartfinancedashboard.model.sme.SMEBusiness;
import com.example.smartfinancedashboard.repository.sme.SMEQuestionnaireRepository;
import com.example.smartfinancedashboard.repository.sme.SMEBusinessRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/sme/questionnaire")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SME')")
public class SMEQuestionnaireController {

    private final SMEQuestionnaireRepository questionnaireRepo;
    private final SMEBusinessRepository businessRepo;

    private static final List<String> QUESTIONS = List.of(
            "How long has your business been operating?",
            "What is your average monthly cash flow?",
            "Do you maintain digital financial records?",
            "Do you have unpaid loans?",
            "What are your key products/services?",
            "What is your customer retention rate?",
            "What challenges limit your business growth?",
            "Do you have a business plan?",
            "Do you have collateral?",
            "What is your expected funding requirement?",
            "How is your monthly sales trend?",
            "What marketing channels do you use?",
            "How do you manage suppliers?",
            "What is your operational cost structure?",
            "Do you use accounting software?"
    );

    @GetMapping("/questions")
    public ResponseEntity<?> getQuestions() {
        return ResponseEntity.ok(QUESTIONS);
    }

    @PostMapping("/submit/{businessId}")
    public ResponseEntity<?> submitAnswers(@PathVariable Long businessId,
                                           @RequestBody List<String> answers) {

        SMEBusiness business = businessRepo.findById(businessId)
                .orElseThrow(() -> new RuntimeException("Business not found"));

        for (int i = 0; i < answers.size(); i++) {
            questionnaireRepo.save(SMEQuestionnaire.builder()
                    .business(business)
                    .questionNo(i + 1)
                    .questionText(QUESTIONS.get(i))
                    .answer(answers.get(i))
                    .build());
        }

        return ResponseEntity.ok(Map.of("message", "Answers submitted successfully"));
    }

    @GetMapping("/answers/{businessId}")
    public ResponseEntity<?> getAnswers(@PathVariable Long businessId) {
        return ResponseEntity.ok(questionnaireRepo.findByBusinessId(businessId));
    }

    @GetMapping("/completed/{businessId}")
    public ResponseEntity<?> isCompleted(@PathVariable Long businessId) {
        boolean exists = questionnaireRepo.existsByBusiness_Id(businessId);
        return ResponseEntity.ok(Map.of("completed", exists));
    }
    // ---------------------------------------------------------
    // Check if a business has already answered the questionnaire
    // GET /api/sme/questionnaire/status/{businessId}
    // returns: { "completed": true/false }
    // ---------------------------------------------------------
    @GetMapping("/status/{businessId}")
    public ResponseEntity<?> getStatus(@PathVariable Long businessId) {

        boolean completed = questionnaireRepo.existsByBusiness_Id(businessId);
        return ResponseEntity.ok(Map.of("completed", completed));
    }
}