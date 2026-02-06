/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/

package com.example.smartfinancedashboard.auth;

public enum Role {
    CENTRAL_ADMIN,  // Central Bank main admin
    BANK_ADMIN,     // Head admin for each bank
    BANK_MANAGER,   // Senior loan officer
    BANK_OFFICER,   // Regular loan officer
    SME             // Small and Medium Enterprise user
}