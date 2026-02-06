/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/

package com.example.smartfinancedashboard.controller.sme;

import com.example.smartfinancedashboard.model.sme.SMEBusiness;
import com.example.smartfinancedashboard.model.sme.SMEUser;
import com.example.smartfinancedashboard.repository.sme.SMEBusinessRepository;
import com.example.smartfinancedashboard.repository.sme.SMEUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sme/business")
@RequiredArgsConstructor
public class SMEBusinessController {

    private final SMEBusinessRepository businessRepository;
    private final SMEUserRepository smeUserRepository;

    // -------- helper: get currently logged-in SME from JWT --------
    private SMEUser getCurrentSme(Authentication auth) {
        if (auth == null || auth.getName() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No authenticated SME user");
        }

        String email = auth.getName();
        return smeUserRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "SME user not found for email: " + email
                ));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBusiness(@PathVariable Long id,
                                            Authentication auth) {

        SMEUser current = getCurrentSme(auth);

        return businessRepository.findById(id)
                .map(biz -> {
                    // make sure this business really belongs to this SME
                    if (!biz.getSmeUser().getId().equals(current.getId())) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body(Map.of("error", "You cannot delete this business"));
                    }

                    businessRepository.delete(biz);
                    return ResponseEntity.ok(Map.of("status", "deleted"));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Business not found")));
    }

    /* ===================== LIST BUSINESSES (CURRENT SME ONLY) ===================== */
    @GetMapping
    public ResponseEntity<List<SMEBusiness>> list(Authentication auth) {
        SMEUser current = getCurrentSme(auth);

        // 🔑 uses your existing repository method
        List<SMEBusiness> businesses = businessRepository.findBySmeUserId(current.getId());

        return ResponseEntity.ok(businesses);
    }

    /* ===================== GET ONE BUSINESS (OWNERSHIP CHECK) ===================== */
    @GetMapping("/{id}")
    public ResponseEntity<SMEBusiness> getOne(@PathVariable Long id, Authentication auth) {
        SMEUser current = getCurrentSme(auth);

        SMEBusiness business = businessRepository.findById(id)
                .filter(b -> b.getSmeUser() != null && b.getSmeUser().getId().equals(current.getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Business not found"));

        return ResponseEntity.ok(business);
    }

    /* ===================== CREATE NEW BUSINESS FOR CURRENT SME ===================== */
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body,
                                    Authentication auth) {

        SMEUser current = getCurrentSme(auth);

        try {
            String businessName     = (String) body.get("businessName");
            String industry         = (String) body.get("industry");
            String location         = (String) body.get("location");
            String bankRelationship = (String) body.getOrDefault("bankRelationship", "");

            // employees → Integer
            Number employeesNum = (Number) body.getOrDefault("employees", 0);
            int employees = employeesNum != null ? employeesNum.intValue() : 0;

            // annualRevenue → Double
            Number revenueNum = (Number) body.getOrDefault("annualRevenue", 0);
            Double annualRevenue =
                    revenueNum != null ? revenueNum.doubleValue() : 0.0;

            if (businessName == null || businessName.isBlank()
                    || industry == null || industry.isBlank()
                    || location == null || location.isBlank()) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Business name, industry and location are required")
                );
            }

            SMEBusiness business = new SMEBusiness();
            business.setBusinessName(businessName);
            business.setIndustry(industry);
            business.setLocation(location);
            business.setBankRelationship(bankRelationship);
            business.setEmployees(employees);
            business.setAnnualRevenue(annualRevenue); // ✅ FIXED – now Double
            business.setRegisteredAt(LocalDateTime.now());
            business.setSmeUser(current);

            SMEBusiness saved = businessRepository.save(business);

            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Invalid business data"));
        }
    }
}