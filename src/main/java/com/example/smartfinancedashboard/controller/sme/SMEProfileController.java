/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/

package com.example.smartfinancedashboard.controller.sme;

import com.example.smartfinancedashboard.model.sme.SMEUser;
import com.example.smartfinancedashboard.repository.sme.SMEUserRepository;
import com.example.smartfinancedashboard.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/sme/profile")
@RequiredArgsConstructor
public class SMEProfileController {

    private final SMEUserRepository smeUsers;

    private final JwtService jwtService;



    @GetMapping("/me")
    public ResponseEntity<?> getMyProfile(@RequestHeader("Authorization") String authHeader) {
        String email = jwtService.extractEmail(authHeader.replace("Bearer ", "").trim());

        SMEUser user = smeUsers.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "name", user.getName(),
                "email", user.getEmail(),
                "role", user.getRole()
        ));
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, String> req,
                                           @RequestHeader("Authorization") String authHeader) {

        String email = jwtService.extractEmail(authHeader.replace("Bearer ", "").trim());
        SMEUser user = smeUsers.findByEmail(email).orElseThrow();

        if (req.containsKey("name")) user.setName(req.get("name"));
        smeUsers.save(user);

        return ResponseEntity.ok(Map.of("message", "Profile updated successfully"));
    }
}