/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/
package com.example.smartfinancedashboard.repository;

import com.example.smartfinancedashboard.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);      // ✅ For login (JwtAuthFilter)

    boolean existsByEmail(String email);
    List<User> findByBankId(Long bankId);
    List<User> findByBranchIdAndRole(Long branchId, String role);// ✅ For registration (AuthController)
}