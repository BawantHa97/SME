/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/
package com.example.smartfinancedashboard.repository;
import com.example.smartfinancedashboard.model.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
    List<LoanApplication> findByBankId(Long bankId);
    List<LoanApplication> findBySmeId(Long smeId);
    List<LoanApplication> findByBranch_Id(Long branchId);
    long countByBankId(Long bankId);  // ✅ total loans
    long countByBankIdAndStatus(Long bankId, String status);
}