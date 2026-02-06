/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/

package com.example.smartfinancedashboard.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.smartfinancedashboard.model.PolicySettings;
import com.example.smartfinancedashboard.repository.PolicySettingsRepository;

import java.util.List;

@RestController
@RequestMapping("/api/admin/policy")
@CrossOrigin(origins = "http://localhost:5173") // Allow frontend (Vite) access
public class AdminPolicyController {

    @Autowired
    private PolicySettingsRepository repo;

    // ✅ GET latest policy
    @GetMapping
    public PolicySettings getLatest() {
        List<PolicySettings> all = repo.findAll();
        if (all.isEmpty()) {
            return null;
        }
        return all.get(all.size() - 1);
    }

    // ✅ POST - update or create a new policy
    @PostMapping
    public PolicySettings updatePolicy(@RequestBody PolicySettings newPolicy) {
        return repo.save(newPolicy);
    }
}