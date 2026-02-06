/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/
package com.example.smartfinancedashboard.controller;

import com.example.smartfinancedashboard.model.User;
import com.example.smartfinancedashboard.model.LoanApplication;
import com.example.smartfinancedashboard.model.Bank;
import com.example.smartfinancedashboard.model.Branch;
import com.example.smartfinancedashboard.repository.UserRepository;
import com.example.smartfinancedashboard.repository.BranchRepository;
import com.example.smartfinancedashboard.repository.BankRepository;
import com.example.smartfinancedashboard.repository.LoanApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manager")
@RequiredArgsConstructor
public class ManagerController {

    private final UserRepository users;
    private final BranchRepository branches;
    private final BankRepository banks;
    private final LoanApplicationRepository loans;

    // ✅ Manager profile info with theme support
    @GetMapping("/me")
    public ResponseEntity<?> getManagerProfile(Authentication auth) {
        String email = (String) auth.getPrincipal();
        User manager = users.findByEmail(email).orElseThrow(() -> new RuntimeException("Manager not found"));

        Branch branch = branches.findById(manager.getBranchId()).orElse(null);
        Bank bank = banks.findById(manager.getBankId()).orElse(null);

        // ✅ Null-safe theme handling
        String themeKey = bank != null && bank.getThemeKey() != null ? bank.getThemeKey() : "default";
        String primary = bank != null && bank.getPrimaryColor() != null ? bank.getPrimaryColor() : "#0b132b";
        String secondary = bank != null && bank.getSecondaryColor() != null ? bank.getSecondaryColor() : "#ffffff";
        String accent = bank != null && bank.getAccentColor() != null ? bank.getAccentColor() : "#5bc0be";

        Map<String, Object> theme = new HashMap<>();
        theme.put("themeKey", themeKey);
        theme.put("primary", primary);
        theme.put("secondary", secondary);
        theme.put("accent", accent);

        Map<String, Object> response = new HashMap<>();
        response.put("name", manager.getName());
        response.put("email", manager.getEmail());
        response.put("role", manager.getRole());
        response.put("bankId", manager.getBankId());
        response.put("bankName", bank != null ? bank.getName() : "Unknown Bank");
        response.put("branchId", manager.getBranchId());
        response.put("branchName", branch != null ? branch.getName() : "Unknown Branch");
        response.put("theme", theme);

        return ResponseEntity.ok(response);
    }

    // ✅ Manager dashboard data
    @GetMapping("/dashboard")
    public ResponseEntity<?> getBranchDashboard(Authentication auth) {
        String email = (String) auth.getPrincipal();
        User manager = users.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Manager not found"));

        Long branchId = manager.getBranchId();

        // 🧾 Fetch all loans for this branch
        List<LoanApplication> loansList = loans.findByBranch_Id(branchId);

        long totalLoans = loansList.size();
        long approved = loansList.stream().filter(l -> "Approved".equalsIgnoreCase(l.getStatus())).count();
        long pending = loansList.stream().filter(l -> "Pending".equalsIgnoreCase(l.getStatus())).count();
        long rejected = loansList.stream().filter(l -> "Rejected".equalsIgnoreCase(l.getStatus())).count();

        // 👥 Fetch all officers under this branch
        var officers = users.findByBranchIdAndRole(branchId, "BANK_OFFICER");

        // 💰 Calculate total and average loan amounts
        double totalAmount = loansList.stream()
                .mapToDouble(l -> l.getAmount() != null ? l.getAmount() : 0)
                .sum();
        double avgLoanAmount = totalLoans > 0 ? totalAmount / totalLoans : 0;

        Map<String, Object> response = new HashMap<>();
        response.put("branchId", branchId);
        response.put("branchName", branches.findById(branchId).map(Branch::getName).orElse("Unknown"));
        response.put("totalLoans", totalLoans);
        response.put("approvedLoans", approved);
        response.put("pendingLoans", pending);
        response.put("rejectedLoans", rejected);
        response.put("totalAmount", totalAmount);
        response.put("averageLoanAmount", avgLoanAmount);
        response.put("officerCount", officers.size());
        response.put("officers", officers);

        return ResponseEntity.ok(response);
    }
}