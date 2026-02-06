/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/
package com.example.smartfinancedashboard.repository.sme;

import com.example.smartfinancedashboard.model.sme.SMEAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SMEAnalysisRepository extends JpaRepository<SMEAnalysis, Long> {

    // ✅ Latest analysis (used by dashboard + chat)
    Optional<SMEAnalysis> findTopByBusiness_IdOrderByCreatedAtDesc(Long businessId);

    // ✅ If you ever need all history
    List<SMEAnalysis> findByBusiness_IdOrderByCreatedAtDesc(Long businessId);
}