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
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/sme/auth")
public class SMEAuthController {

    private final SMEUserRepository smeUsers;
    private final BCryptPasswordEncoder encoder;
    private final JwtService jwtService;

    public SMEAuthController(SMEUserRepository smeUsers,
                             BCryptPasswordEncoder encoder,
                             JwtService jwtService) {
        this.smeUsers = smeUsers;
        this.encoder = encoder;      // ✅ FIXED
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> req) {
        String email = req.get("email");
        String password = req.get("password");
        String name = req.get("name");

        if (smeUsers.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email already registered"));
        }

        // Save new SME user
        SMEUser user = SMEUser.builder()
                .email(email)
                .name(name)
                .passwordHash(encoder.encode(password))   // ✅ FIXED
                .role("SME")
                .build();

        smeUsers.save(user);

        // Generate token
        String token = jwtService.generateToken(email, "SME");

        return ResponseEntity.ok(Map.of(
                "token", token,
                "email", user.getEmail(),
                "name", user.getName(),
                "role", user.getRole()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> req) {
        String email = req.get("email");
        String password = req.get("password");

        var user = smeUsers.findByEmail(email).orElse(null);

        if (user == null || !encoder.matches(password, user.getPasswordHash())) {   // ✅ FIXED
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }

        String token = jwtService.generateToken(email, "SME");

        return ResponseEntity.ok(Map.of(
                "token", token,
                "email", user.getEmail(),
                "name", user.getName(),
                "role", user.getRole()
        ));
    }
}