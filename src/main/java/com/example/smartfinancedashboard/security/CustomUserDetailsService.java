/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/
package com.example.smartfinancedashboard.security;

import com.example.smartfinancedashboard.model.User;
import com.example.smartfinancedashboard.model.sme.SMEUser;
import com.example.smartfinancedashboard.repository.UserRepository;
import com.example.smartfinancedashboard.repository.sme.SMEUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;        // BANK users
    private final SMEUserRepository smeUserRepository;  // SME users

    private String normalizeRole(String role, String fallback) {
        String r = (role == null || role.isBlank()) ? fallback : role.trim();
        return r.startsWith("ROLE_") ? r : "ROLE_" + r;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // 1) BANK user
        var bankOpt = userRepository.findByEmail(username);
        if (bankOpt.isPresent()) {
            User u = bankOpt.get();

            String authority = normalizeRole(u.getRole(), "BANK");
            List<GrantedAuthority> authorities =
                    List.of(new SimpleGrantedAuthority(authority));

            return new org.springframework.security.core.userdetails.User(
                    u.getEmail(),
                    u.getPasswordHash(), // make sure this is correct field name
                    authorities
            );
        }

        // 2) SME user
        var smeOpt = smeUserRepository.findByEmail(username);
        if (smeOpt.isPresent()) {
            SMEUser s = smeOpt.get();

            String authority = normalizeRole(s.getRole(), "SME");
            List<GrantedAuthority> authorities =
                    List.of(new SimpleGrantedAuthority(authority));

            return new org.springframework.security.core.userdetails.User(
                    s.getEmail(),
                    s.getPasswordHash(), // make sure this is correct field name
                    authorities
            );
        }

        throw new UsernameNotFoundException("User not found with email: " + username);
    }
}