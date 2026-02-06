/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/
package com.example.smartfinancedashboard.controller;

import com.example.smartfinancedashboard.model.*;
import com.example.smartfinancedashboard.repository.*;
import com.example.smartfinancedashboard.security.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/branches") // ✅ CHANGED root path
public class BranchController {

    private final BranchRepository branches;
    private final UserRepository users;
    private final BankRepository banks;
    private final BCryptPasswordEncoder encoder;
    private final JwtService jwtService;

    public BranchController(BranchRepository branches, UserRepository users, BankRepository banks,
                            BCryptPasswordEncoder encoder, JwtService jwtService) {
        this.branches = branches;
        this.users = users;
        this.banks = banks;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    // 🏢 Get all branches for current bank
    @GetMapping("/list") // ✅ Changed path to /api/branches/list
    public ResponseEntity<?> listBranches(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "").trim();
        String email = jwtService.extractEmail(token);
        var admin = users.findByEmail(email).orElseThrow();
        var list = branches.findByBankId(admin.getBankId());
        return ResponseEntity.ok(list);
    }

    // ➕ Add a new branch
    @PostMapping("/add") // ✅ Now at /api/branches/add
    public ResponseEntity<?> addBranch(@RequestBody Map<String, String> req,
                                       @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "").trim();
        String email = jwtService.extractEmail(token);
        var admin = users.findByEmail(email).orElseThrow();

        Branch branch = Branch.builder()
                .name(req.get("name"))
                .code(req.get("code"))
                .location(req.get("location"))
                .bank(banks.findById(admin.getBankId()).get())
                .build();

        branches.save(branch);
        return ResponseEntity.ok(Map.of("message", "Branch added successfully"));
    }

    // 👤 Add manager to branch
    @PostMapping("/{branchId}/manager")
    public ResponseEntity<?> addManager(@PathVariable Long branchId, @RequestBody Map<String, String> req) {
        var branch = branches.findById(branchId).orElseThrow();
        if (users.findByEmail(req.get("email")).isPresent())
            return ResponseEntity.badRequest().body(Map.of("error", "Email already exists"));

        User manager = User.builder()
                .name(req.get("name"))
                .email(req.get("email"))
                .passwordHash(encoder.encode(req.get("password")))
                .role("BANK_MANAGER")
                .bankId(branch.getBank().getId())
                .branchId(branchId)
                .build();

        users.save(manager);
        branch.setManager(manager);
        branches.save(branch);

        return ResponseEntity.ok(Map.of("message", "Manager added successfully"));
    }

    // ❌ Delete a branch
    @DeleteMapping("/{branchId}")
    public ResponseEntity<?> deleteBranch(@PathVariable Long branchId) {
        if (!branches.existsById(branchId))
            return ResponseEntity.status(404).body(Map.of("error", "Branch not found"));
        branches.deleteById(branchId);
        return ResponseEntity.ok(Map.of("message", "Branch deleted successfully"));
    }

    // 🗑️ Remove Manager from branch
    @DeleteMapping("/{branchId}/manager")
    public ResponseEntity<?> removeManager(@PathVariable Long branchId) {
        var branch = branches.findById(branchId).orElseThrow();
        if (branch.getManager() == null) {
            return ResponseEntity.status(404).body(Map.of("error", "No manager assigned"));
        }

        users.deleteById(branch.getManager().getId());
        branch.setManager(null);
        branches.save(branch);

        return ResponseEntity.ok(Map.of("message", "Manager removed successfully"));
    }
}