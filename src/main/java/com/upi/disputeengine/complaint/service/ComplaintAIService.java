
package com.upi.disputeengine.complaint.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.upi.disputeengine.complaint.dto.ComplaintResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ComplaintAIService {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ComplaintAIService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public ComplaintResponse understandComplaint(String complaintText) {

        String prompt = """
                You are an AI assistant for DisputeFlow, a UPI complaint
                analysis system.

                Supported languages: Hindi, English and Hinglish.

                Analyze the customer's complaint.

                Identify:
                1. Language used.
                2. Complaint category.
                3. A short summary in English.

                Allowed categories:
                BENEFICIARY_NOT_CREDITED
                PAYMENT_FAILED
                DUPLICATE_PAYMENT
                WRONG_TRANSFER
                OTHER

                Do not invent transaction details.
                Do not claim a refund has been issued.
                Do not make financial decisions.

                Return only valid JSON in this format:
                {
                  "issueType": "CATEGORY",
                  "language": "English, Hindi, or Hinglish",
                  "message": "Short complaint summary"
                }

                Customer complaint:
                """ + complaintText;

        try {
            String aiResponse = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();

            if (aiResponse == null || aiResponse.isBlank()) {
                throw new IllegalStateException("AI returned an empty response.");
            }

            String cleaned = aiResponse.trim();

            if (cleaned.startsWith("```")) {
                cleaned = cleaned
                        .replaceAll("^```(?:json)?\\s*", "")
                        .replaceAll("\\s*```$", "");
            }

            ComplaintResponse response =
                    objectMapper.readValue(cleaned, ComplaintResponse.class);

            if (response.getIssueType() == null ||
                    response.getLanguage() == null ||
                    response.getMessage() == null) {
                throw new IllegalStateException("AI response is incomplete.");
            }

            String issue = response.getIssueType().trim().toUpperCase();

            if (!issue.matches(
                    "BENEFICIARY_NOT_CREDITED|PAYMENT_FAILED|" +
                    "DUPLICATE_PAYMENT|WRONG_TRANSFER|OTHER")) {
                issue = "OTHER";
            }

            response.setIssueType(issue);
            return response;

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to analyze complaint: " + exception.getMessage(),
                    exception
            );
        }
    }
}
