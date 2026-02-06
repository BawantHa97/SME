/*
Name: Kahawaththa Liyanage Bawantha Harshana Janeshwara
Student ID: M24W0179
University: The Kyoto College of Graduate Studies for Informatics
Project: SME Loan Readiness Tool
Date: 2026-01-23
*/
package com.example.smartfinancedashboard.service;

import com.example.smartfinancedashboard.model.sme.SMEBusiness;
import com.example.smartfinancedashboard.model.sme.SMEQuestionnaire;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIService {

    private static final String OLLAMA_URL = "http://localhost:11434/api/chat";
    private static final String MODEL_NAME = "phi3:3.8b";

    private final ObjectMapper objectMapper;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .build();

    /**
     * Main method: build prompt from business + questionnaire, call Ollama,
     * clean the JSON, and return a JsonNode.
     * If anything fails, we return a simple rule-based fallback.
     */
    public JsonNode analyzeBusiness(SMEBusiness business, List<SMEQuestionnaire> answers) {
        try {
            String prompt = buildPrompt(business, answers);
            String rawContent = callAiWithPrompt(prompt);

            log.info("AIService: raw AI message content = {}", rawContent);

            String cleanedJson = extractAndCleanJson(rawContent);

            log.debug("AIService: cleaned JSON text = {}", cleanedJson);

            JsonNode node = objectMapper.readTree(cleanedJson);
            log.debug("AIService: parsed JSON successfully");
            return node;
        } catch (Exception ex) {
            log.error("AIService: error during AI analysis, falling back to rule-based analysis", ex);
            return buildFallbackAnalysis(business, answers);
        }
    }

    /**
     * Simple chat-style helper used by SMEChatController.
     * (Kept compatible with your existing controller.)
     */
    public String chatBusinessTips(String context, String question) {
        try {
            String prompt = "You are a Sri Lankan SME loan advisor. " +
                    "Use the following context about the SME and then answer the user's question briefly and clearly.\n\n" +
                    "=== SME CONTEXT ===\n" + context + "\n\n" +
                    "=== QUESTION ===\n" + question + "\n\n" +
                    "Give your answer in 2–3 short paragraphs, no Markdown.";

            String content = callAiWithPrompt(prompt);
            // For chat we just return the plain content (no JSON expected)
            return content;
        } catch (Exception e) {
            log.error("AIService: chatBusinessTips failed", e);
            return "Sorry, the advisory assistant is temporarily unavailable. Please try again in a moment.";
        }
    }

    // ------------------ Internal helpers ------------------

    private String buildPrompt(SMEBusiness business, List<SMEQuestionnaire> answers) {
        StringBuilder sb = new StringBuilder();

        sb.append("You are an SME loan readiness assistant for Sri Lankan banks.\n")
                .append("Analyze the SME and return ONLY valid JSON in the exact structure below.\n\n")
                .append("### STRICT RULES ###\n")
                .append("- Respond with VALID JSON only.\n")
                .append("- Do NOT wrap JSON in ```json fences.\n")
                .append("- Do NOT include comments (no // or /* */).\n")
                .append("- All keys must be in double quotes.\n\n")
                .append("### REQUIRED JSON SHAPE ###\n")
                .append("{\n")
                .append("  \"summary\": \"string\",\n")
                .append("  \"strengths\": [\"string\", \"string\"],\n")
                .append("  \"weaknesses\": [\"string\"],\n")
                .append("  \"improvements\": [\"string\"],\n")
                .append("  \"bank_suggestions\": [\"string\"],\n")
                .append("  \"loan_plans\": [\"string\"],\n")
                .append("  \"financial_ratios\": [\n")
                .append("    { \"name\": \"string\", \"value\": \"string\", \"interpretation\": \"string\" }\n")
                .append("  ],\n")
                .append("  \"management_assessment\": {\n")
                .append("    \"experience\": \"string\",\n")
                .append("    \"governance\": \"string\",\n")
                .append("    \"risk_behaviour\": \"string\"\n")
                .append("  },\n")
                .append("  \"document_checklist\": [\n")
                .append("    { \"name\": \"string\", \"importance\": \"HIGH|MEDIUM|LOW\" }\n")
                .append("  ],\n")
                .append("  \"final_score\": 0\n")
                .append("}\n\n")
                .append("Now here is the SME data:\n\n")
                .append("Business name: ").append(nullSafe(business.getBusinessName())).append("\n")
                .append("Industry: ").append(nullSafe(business.getIndustry())).append("\n")
                .append("Location: ").append(nullSafe(business.getLocation())).append("\n")
                .append("Annual revenue: ").append(business.getAnnualRevenue()).append("\n")
                .append("Employees: ").append(business.getEmployees()).append("\n")
                .append("Registered at: ");

        if (business.getRegisteredAt() != null) {
            sb.append(business.getRegisteredAt().format(DateTimeFormatter.ISO_LOCAL_DATE));
        } else {
            sb.append("N/A");
        }
        sb.append("\n")
                .append("Bank relationship: ").append(nullSafe(business.getBankRelationship())).append("\n\n")
                .append("### Questionnaire answers ###\n");

        if (answers == null || answers.isEmpty()) {
            sb.append("No questionnaire answers available.\n");
        } else {
            for (SMEQuestionnaire q : answers) {
                sb.append("Q").append(q.getQuestionNo()).append(": ")
                        .append(nullSafe(q.getQuestionText())).append("\n")
                        .append("A: ").append(nullSafe(q.getAnswer())).append("\n\n");
            }
        }

        sb.append("Please perform a realistic, conservative risk assessment for a Sri Lankan bank and respond ONLY with JSON.");

        return sb.toString();
    }

    private String nullSafe(String s) {
        return s == null ? "N/A" : s;
    }

    /**
     * Calls Ollama /api/chat and returns the assistant message content as plain text.
     */
    private String callAiWithPrompt(String prompt) throws IOException {
        log.info("AIService: calling model '{}' at {}", MODEL_NAME, OLLAMA_URL);

        ObjectNode root = objectMapper.createObjectNode();
        root.put("model", MODEL_NAME);
        root.put("stream", false);

        ArrayNode messages = root.putArray("messages");
        ObjectNode sys = messages.addObject();
        sys.put("role", "system");
        sys.put("content", "You are a smart SME loan analysis assistant for Sri Lankan banks.");
        ObjectNode user = messages.addObject();
        user.put("role", "user");
        user.put("content", prompt);

        String reqJson = objectMapper.writeValueAsString(root);

        RequestBody body = RequestBody.create(
                reqJson,
                MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url(OLLAMA_URL)
                .post(body)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            int status = response.code();
            log.info("AIService: HTTP status from AI server = {}", status);

            if (!response.isSuccessful()) {
                throw new IOException("AI server HTTP " + status);
            }

            String responseBody = response.body() != null ? response.body().string() : "";
            log.debug("AIService: raw HTTP body from AI server = {}", responseBody);

            JsonNode rootNode = objectMapper.readTree(responseBody);
            String content = rootNode.path("message").path("content").asText("");

            if (content == null || content.isBlank()) {
                throw new IOException("Empty content from AI server");
            }

            return content;
        }
    }

    /**
     * Removes ``` fences and any // comments so Jackson can parse.
     */
    private String extractAndCleanJson(String rawContent) {
        if (rawContent == null) return "{}";

        String json = rawContent.trim();

        // Strip ```json and ``` fences if present
        if (json.startsWith("```")) {
            int firstNewline = json.indexOf('\n');
            if (firstNewline > 0) {
                json = json.substring(firstNewline + 1);
            }
        }
        if (json.endsWith("```")) {
            json = json.substring(0, json.lastIndexOf("```")).trim();
        }

        // Remove // comments (full-line or inline)
        StringBuilder sb = new StringBuilder();
        String[] lines = json.split("\n");
        for (String line : lines) {
            int commentIdx = line.indexOf("//");
            if (commentIdx >= 0) {
                line = line.substring(0, commentIdx);
            }
            sb.append(line).append("\n");
        }

        json = sb.toString().trim();

        log.debug("AIService: safe JSON text = {}", json);
        return json;
    }

    /**
     * Fallback JSON if Ollama fails or returns invalid JSON.
     * Still follows the same structure so your frontend can show it.
     */
    private JsonNode buildFallbackAnalysis(SMEBusiness business, List<SMEQuestionnaire> answers) {
        ObjectNode root = objectMapper.createObjectNode();

        String businessName = business.getBusinessName() != null
                ? business.getBusinessName()
                : "this SME";

        root.put("summary", businessName + " has provided limited data. " +
                "This is an automated rule-based assessment generated without AI due to a temporary issue.");

        // strengths
        ArrayNode strengths = root.putArray("strengths");
        if (business.getAnnualRevenue() != null && business.getAnnualRevenue() > 0) {
            strengths.add("Has reported annual revenue of " + business.getAnnualRevenue());
        }
        if (business.getEmployees() != null && business.getEmployees() > 0) {
            strengths.add("Provides employment to " + business.getEmployees() + " staff members.");
        }
        strengths.add("Basic business profile is recorded in the system.");

        // weaknesses
        ArrayNode weaknesses = root.putArray("weaknesses");
        weaknesses.add("AI-powered qualitative assessment is temporarily unavailable.");
        weaknesses.add("Questionnaire-based risk analysis could not be fully processed.");

        // improvements
        ArrayNode improvements = root.putArray("improvements");
        improvements.add("Provide complete and up-to-date questionnaire answers for deeper analysis.");
        improvements.add("Maintain digital financial records and keep bank statements ready for review.");

        // bank suggestions
        ArrayNode bankSuggestions = root.putArray("bank_suggestions");
        bankSuggestions.add("Use this summary as a preliminary view only; conduct a full credit assessment before loan approval.");
        bankSuggestions.add("Request complete financial documentation (bank statements, tax returns, etc.) from the SME.");

        // loan plans
        ArrayNode loanPlans = root.putArray("loan_plans");
        loanPlans.add("Consider a small working capital facility after full documentation and KYC checks.");
        loanPlans.add("Use cautious limits until a complete AI/credit analysis can be performed.");

        // financial_ratios (empty but valid)
        ArrayNode ratios = root.putArray("financial_ratios");
        ObjectNode r = ratios.addObject();
        r.put("name", "Debt-to-income ratio");
        r.put("value", "N/A");
        r.put("interpretation", "Not calculated because AI service was unavailable.");

        // management_assessment
        ObjectNode mgmt = root.putObject("management_assessment");
        mgmt.put("experience", "Not fully evaluated because AI service was unavailable.");
        mgmt.put("governance", "Governance practices cannot be scored without qualitative analysis.");
        mgmt.put("risk_behaviour", "Risk behaviour could not be evaluated from the available data.");

        // document_checklist
        ArrayNode docs = root.putArray("document_checklist");
        ObjectNode d1 = docs.addObject();
        d1.put("name", "Bank statements (last 6–12 months)");
        d1.put("importance", "HIGH");
        ObjectNode d2 = docs.addObject();
        d2.put("name", "Latest financial statements / income records");
        d2.put("importance", "HIGH");

        // final_score – neutral mid score
        root.put("final_score", 50);

        return root;
    }
}