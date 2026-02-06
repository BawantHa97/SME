/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/
package com.example.smartfinancedashboard.controller;

import com.example.smartfinancedashboard.model.PolicySettings;
import com.example.smartfinancedashboard.repository.BankRepository;
import com.example.smartfinancedashboard.repository.PolicyRepository;
import com.example.smartfinancedashboard.repository.UserRepository;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/admin/report")
public class ReportController {

    private final PolicyRepository policyRepo;
    private final BankRepository bankRepo;
    private final UserRepository userRepo;

    public ReportController(PolicyRepository policyRepo, BankRepository bankRepo, UserRepository userRepo) {
        this.policyRepo = policyRepo;
        this.bankRepo = bankRepo;
        this.userRepo = userRepo;
    }

    @GetMapping(value = "/quarterly", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> generateQuarterlyReport() {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();

            // Title Section
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD, BaseColor.DARK_GRAY);
            Paragraph title = new Paragraph("Smart Finance Quarterly Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // Date + Quarter
            LocalDate today = LocalDate.now();
            int quarter = (today.getMonthValue() - 1) / 3 + 1;
            Paragraph dateInfo = new Paragraph(
                    "Date: " + today.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + today.getYear() +
                            "  |  Quarter: Q" + quarter,
                    new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.GRAY)
            );
            dateInfo.setAlignment(Element.ALIGN_CENTER);
            dateInfo.setSpacingAfter(25);
            document.add(dateInfo);

            // Fetch data from DB
            List<PolicySettings> policies = policyRepo.findAll();
            PolicySettings p = policies.isEmpty() ? null : policies.get(0);
            long totalBanks = bankRepo.count();
            long totalUsers = userRepo.count();
            long smeUsers = userRepo.findAll().stream()
                    .filter(u -> u.getRole() != null && u.getRole().contains("SME"))
                    .count();

            // Data Table
            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(80);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(20f);

            addRow(table, "Policy Rate (%)", p != null ? String.valueOf(p.getPolicyRate()) : "N/A");
            addRow(table, "Savings Rate (%)", p != null ? String.valueOf(p.getSavingsRate()) : "N/A");
            addRow(table, "Reserve Ratio (%)", p != null ? String.valueOf(p.getReserveRatio()) : "N/A");
            addRow(table, "Registered Banks", String.valueOf(totalBanks));
            addRow(table, "Total SMEs Registered", String.valueOf(smeUsers));
            addRow(table, "System Users (All Roles)", String.valueOf(totalUsers));

            document.add(table);

            // Footer / Summary
            Paragraph summary = new Paragraph(
                    "This report provides a consolidated view of policy and SME performance metrics for the current quarter.\n" +
                            "Generated automatically by the Smart Finance AI-based system.",
                    new Font(Font.FontFamily.HELVETICA, 11, Font.ITALIC, BaseColor.GRAY)
            );
            summary.setAlignment(Element.ALIGN_CENTER);
            document.add(summary);

            document.close();

            // Return PDF response
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "inline; filename=Quarterly_Report.pdf");
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(out.toByteArray());

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    private void addRow(PdfPTable table, String key, String value) {
        PdfPCell cell1 = new PdfPCell(new Phrase(key));
        PdfPCell cell2 = new PdfPCell(new Phrase(value));
        cell1.setBackgroundColor(BaseColor.LIGHT_GRAY);
        cell1.setPadding(8);
        cell2.setPadding(8);
        table.addCell(cell1);
        table.addCell(cell2);
    }
}