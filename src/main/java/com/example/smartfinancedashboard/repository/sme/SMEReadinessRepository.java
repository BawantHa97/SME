/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/
package com.example.smartfinancedashboard.repository.sme;

import com.example.smartfinancedashboard.model.sme.SMEReadinessAssessment;
import com.example.smartfinancedashboard.model.sme.SMEUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SMEReadinessRepository extends JpaRepository<SMEReadinessAssessment, Long> {

    List<SMEReadinessAssessment> findByOwnerOrderByCreatedAtDesc(SMEUser owner);
}