/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/

package com.example.smartfinancedashboard.admin;

import com.example.smartfinancedashboard.model.Bank;
import com.example.smartfinancedashboard.repository.BankRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/admin/banks")
@PreAuthorize("hasAnyRole('ADMIN', 'BANK_ADMIN')")
public class AdminBankController {

    private final BankRepository repo;

    public AdminBankController(BankRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Bank> listBanks() {
        return repo.findAll();
    }

    @PostMapping
    public Bank addBank(@RequestBody Bank b) {
        return repo.save(b);
    }

    @PutMapping("/{id}/toggle")
    public Map<String, Object> toggleBank(@PathVariable Long id) {
        var bank = repo.findById(id).orElseThrow();

        // ✅ use isActive() for Boolean fields
        boolean current = Boolean.TRUE.equals(bank.getActive());
        boolean newStatus = !current;
        bank.setActive(newStatus);

        repo.save(bank);

        return Map.of(
                "status", "updated",
                "active", newStatus
        );
    }
}