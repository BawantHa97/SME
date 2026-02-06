/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/
package com.example.smartfinancedashboard.repository;

import com.example.smartfinancedashboard.model.PolicySettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PolicySettingsRepository extends JpaRepository<PolicySettings, Long> {
}