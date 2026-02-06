/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/
package com.example.smartfinancedashboard.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import com.example.smartfinancedashboard.model.Bank;
import com.example.smartfinancedashboard.model.User;
import com.example.smartfinancedashboard.model.LoanApplication;
import com.example.smartfinancedashboard.repository.BankRepository;
import com.example.smartfinancedashboard.repository.UserRepository;
import com.example.smartfinancedashboard.repository.LoanApplicationRepository;
import com.example.smartfinancedashboard.repository.BranchRepository;
import com.example.smartfinancedashboard.security.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/bank-admin")
public class BankAdminController {

    private final BankRepository banks;
    private final UserRepository users;
    private final BranchRepository branches;
    private final LoanApplicationRepository loans;
    private final BCryptPasswordEncoder encoder;
    private final JwtService jwtService;

    public BankAdminController(
            BankRepository banks,
            UserRepository users,
            BranchRepository branches,
            LoanApplicationRepository loans,
            BCryptPasswordEncoder encoder,
            JwtService jwtService
    ) {
        this.banks = banks;
        this.users = users;
        this.branches = branches;
        this.loans = loans;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    // ============================================
    // 🏦 Get logged-in bank admin info
    // ============================================
    @PreAuthorize("hasAnyRole('ADMIN', 'BANK_ADMIN', 'BANK_MANAGER')")
    @GetMapping("/me")
    public ResponseEntity<?> getMyBank(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "").trim();
            String email = jwtService.extractEmail(token);

            if (email == null) {
                return ResponseEntity.status(401).body(Map.of("error", "Token parse failed"));
            }

            var user = users.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            var bank = banks.findById(user.getBankId())
                    .orElseThrow(() -> new RuntimeException("Bank not found"));

            // Theme mapping
            Map<String, Object> theme = switch (bank.getName()) {
                case "Commercial Bank" -> Map.of("themeKey", "commercial",
                        "viewKey", "commercialView",
                        "primary", "#0044CC",
                        "secondary", "#FFFFFF",
                        "accent", "#002F6C");
                case "Sampath Bank" -> Map.of("themeKey", "sampath",
                        "viewKey", "sampathView",
                        "primary", "#FF6F00",
                        "secondary", "#FFFFFF",
                        "accent", "#F57C00");
                case "Hatton National Bank" -> Map.of("themeKey", "hnb",
                        "viewKey", "hnbView",
                        "primary", "#0056A6",
                        "secondary", "#FFD700",
                        "accent", "#003B73");
                case "People’s Bank" -> Map.of("themeKey", "peoples",
                        "viewKey", "peoplesView",
                        "primary", "#B50000",
                        "secondary", "#FFD700",
                        "accent", "#E60000");
                case "Bank of Ceylon" -> Map.of("themeKey", "boc",
                        "viewKey", "bocView",
                        "primary", "#FFD700",
                        "secondary", "#003366",
                        "accent", "#FFCC00");
                default -> Map.of(
                        "themeKey", "default",
                        "viewKey", "defaultView",
                        "primary", "#0F172A",
                        "secondary", "#1E293B",
                        "accent", "#3B82F6");
            };

            long branchCount = branches.countByBankId(bank.getId());
            long totalLoans = loans.countByBankId(bank.getId());
            long pendingLoans = loans.countByBankIdAndStatus(bank.getId(), "PENDING");

            Map<String, Object> response = new HashMap<>();
            response.put("bankName", bank.getName());
            response.put("bankCode", bank.getCode());
            response.put("role", user.getRole());
            response.put("theme", theme);
            response.put("branchCount", branchCount);
            response.put("totalLoans", totalLoans);
            response.put("pendingLoans", pendingLoans);

            if ("BANK_MANAGER".equals(user.getRole())) {
                response.put("branchId", user.getBranchId());
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }

    // ============================================
    // 🏢 Get all branches of the logged-in bank
    // ============================================
    @GetMapping("/branches")
    public ResponseEntity<?> getBranches(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "").trim();
        String email = jwtService.extractEmail(token);

        if (email == null)
            return ResponseEntity.status(401).body(Map.of("error", "Token parse failed"));

        User admin = users.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        var branchList = branches.findByBankId(admin.getBankId()).stream().map(branch -> {
            var manager = branch.getManager();

            Map<String, Object> map = new HashMap<>();
            map.put("id", branch.getId());
            map.put("name", branch.getName());
            map.put("code", branch.getCode());
            map.put("location", branch.getLocation());

            if (manager != null) {
                map.put("manager", Map.of(
                        "name", manager.getName(),
                        "email", manager.getEmail()
                ));
            } else {
                map.put("manager", null);
            }

            return map;
        }).toList();

        return ResponseEntity.ok(branchList);
    }

    // ============================================
    // 🧍 Add new employee
    // ============================================
    @PostMapping("/employees")
    public ResponseEntity<?> addEmployee(@RequestBody Map<String, String> req) {
        try {
            Long bankId = Long.parseLong(req.get("bankId"));
            String name = req.get("name");
            String email = req.get("email");
            String password = req.get("password");
            String role = req.get("role");

            if (users.findByEmail(email).isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email already registered"));
            }

            User u = User.builder()
                    .name(name)
                    .email(email)
                    .passwordHash(encoder.encode(password))
                    .role(role)
                    .bankId(bankId)
                    .build();

            users.save(u);
            return ResponseEntity.ok(Map.of("message", "Employee added successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // ============================================
    // 🗑 Delete employee
    // ============================================
    @DeleteMapping("/employees/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable Long id) {
        if (!users.existsById(id))
            return ResponseEntity.status(404).body(Map.of("error", "Employee not found"));
        users.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Employee deleted successfully"));
    }

    // ============================================
    // 💰 Get loans for bank
    // ============================================
    @GetMapping("/loans/{bankId}")
    public ResponseEntity<?> getLoans(@PathVariable Long bankId) {
        List<LoanApplication> bankLoans = loans.findByBankId(bankId);
        return ResponseEntity.ok(bankLoans);
    }

    // ============================================
    // ✔ Approve/Reject Loan
    // ============================================
    @PutMapping("/loans/{loanId}")
    public ResponseEntity<?> updateLoanStatus(@PathVariable Long loanId, @RequestBody Map<String, String> req) {
        return loans.findById(loanId).map(loan -> {
            loan.setStatus(req.get("status"));
            loans.save(loan);
            return ResponseEntity.ok(Map.of(
                    "message", "Loan status updated",
                    "newStatus", loan.getStatus()
            ));
        }).orElse(ResponseEntity.status(404).body(Map.of("error", "Loan not found")));
    }
}