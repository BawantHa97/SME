/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/
package com.example.smartfinancedashboard;

import com.example.smartfinancedashboard.model.Bank;
import com.example.smartfinancedashboard.model.PolicySettings;
import com.example.smartfinancedashboard.model.User;
import com.example.smartfinancedashboard.repository.BankRepository;
import com.example.smartfinancedashboard.repository.PolicyRepository;
import com.example.smartfinancedashboard.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedUsersAndBanks(UserRepository users,
                                        BankRepository banks,
                                        PolicyRepository policies,
                                        BCryptPasswordEncoder enc) {

        return args -> {

            /* ===========================================================
               🏦 Seed Banks
               =========================================================== */
            if (banks.count() == 0) {
                banks.save(Bank.builder().name("Bank of Ceylon").code("BOC001").region("Western").active(true).build());
                banks.save(Bank.builder().name("People’s Bank").code("PBK002").region("Central").active(true).build());
                banks.save(Bank.builder().name("Hatton National Bank").code("HNB003").region("Southern").active(true).build());
                banks.save(Bank.builder().name("Sampath Bank").code("SAMP004").region("Western").active(true).build());
                banks.save(Bank.builder().name("Commercial Bank").code("COM005").region("National").active(true).build());
            }

            /* ===========================================================
               🧠 Seed Central Admin
               =========================================================== */
            if (users.findByEmail("admin@central.gov").isEmpty()) {
                users.save(User.builder()
                        .name("Central Admin")
                        .email("admin@central.gov")
                        .passwordHash(enc.encode("Admin@123"))
                        .role("ADMIN")
                        .build());
            }

            /* ===========================================================
               🏛️ Seed Bank Admins
               =========================================================== */
            if (users.findByEmail("admin@boc.lk").isEmpty()) {
                users.save(User.builder()
                        .name("BOC Admin")
                        .email("admin@boc.lk")
                        .passwordHash(enc.encode("Boc@123"))
                        .role("BANK_ADMIN")
                        .bankId(1L)
                        .build());
            }

            if (users.findByEmail("admin@peoples.lk").isEmpty()) {
                users.save(User.builder()
                        .name("People’s Bank Admin")
                        .email("admin@peoples.lk")
                        .passwordHash(enc.encode("People@123"))
                        .role("BANK_ADMIN")
                        .bankId(2L)
                        .build());
            }

            if (users.findByEmail("admin@hnb.lk").isEmpty()) {
                users.save(User.builder()
                        .name("HNB Admin")
                        .email("admin@hnb.lk")
                        .passwordHash(enc.encode("Hnb@123"))
                        .role("BANK_ADMIN")
                        .bankId(3L)
                        .build());
            }

            if (users.findByEmail("admin@sampath.lk").isEmpty()) {
                users.save(User.builder()
                        .name("Sampath Bank Admin")
                        .email("admin@sampath.lk")
                        .passwordHash(enc.encode("Sampath@123"))
                        .role("BANK_ADMIN")
                        .bankId(4L)
                        .build());
            }

            if (users.findByEmail("admin@commercial.lk").isEmpty()) {
                users.save(User.builder()
                        .name("Commercial Bank Admin")
                        .email("admin@commercial.lk")
                        .passwordHash(enc.encode("Commercial@123"))
                        .role("BANK_ADMIN")
                        .bankId(5L)
                        .build());
            }

            /* ===========================================================
               📜 Seed Policy Defaults
               =========================================================== */
            if (policies.count() == 0) {
                policies.save(PolicySettings.builder()
                        .policyRate(8.5)
                        .savingsRate(6.2)
                        .reserveRatio(3.0)
                        .build());
            }

            /* ===========================================================
               🔧 FIX EXISTING USERS WITH PLAIN TEXT PASSWORDS
               =========================================================== */
            for (User u : users.findAll()) {

                String pass = u.getPasswordHash();

                // skip users who already have BCrypt
                if (pass != null && !pass.startsWith("$2a$")) {
                    u.setPasswordHash(enc.encode(pass));
                    users.save(u);
                    System.out.println("🔐 Fixed password for: " + u.getEmail());
                }
            }
        };
    }
}