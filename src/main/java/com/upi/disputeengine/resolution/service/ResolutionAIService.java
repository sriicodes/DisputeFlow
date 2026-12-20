
package com.upi.disputeengine.resolution.service;

import com.upi.disputeengine.dispute.entity.DisputeCase;
import com.upi.disputeengine.rag.service.RbiPolicyRetrievalService;

import org.springframework.ai.document.Document;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ResolutionAIService {

    private final ChatClient chatClient;
    private final RbiPolicyRetrievalService retrievalService;

    public ResolutionAIService(
            ChatClient.Builder chatClientBuilder,
            RbiPolicyRetrievalService retrievalService) {

        this.chatClient = chatClientBuilder.build();
        this.retrievalService = retrievalService;
    }

    public GeneratedProposal generateProposal(DisputeCase disputeCase) {

        List<Document> documents = retrievePolicies(disputeCase);

        String prompt = buildPrompt(disputeCase, documents);

        String response = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        if (response == null || response.isBlank()) {
            throw new IllegalStateException(
                    "AI returned an empty resolution proposal."
            );
        }

        String cleanedResponse = response.trim();

        if (cleanedResponse.length() < 250) {
            throw new IllegalStateException(
                    "AI response appears incomplete. Proposal was not saved."
            );
        }

        String references = documents.stream()
                .map(document -> {
                    Object source =
                            document.getMetadata().get("source");

                    Object page =
                            document.getMetadata().get("pageNumber");

                    return "Source: " + source + ", Page: " + page;
                })
                .distinct()
                .collect(Collectors.joining("\n"));

        return new GeneratedProposal(cleanedResponse, references);
    }

    private List<Document> retrievePolicies(DisputeCase disputeCase) {

        String question = """
                What RBI policy provisions apply to this UPI dispute?
                Issue type: %s
                Transaction amount: %s
                """.formatted(
                disputeCase.getIssueType(),
                disputeCase.getTransaction().getAmount()
        );

        List<Document> documents =
                retrievalService.retrieveRelevantPolicies(question);

        if (documents.isEmpty()) {
            throw new IllegalStateException(
                    "No relevant RBI policy passages found."
            );
        }

        return documents;
    }

    
private String buildPrompt(
        DisputeCase disputeCase,
        List<Document> documents) {

    StringBuilder context = new StringBuilder();

    for (Document document : documents) {
        context.append("\nSource: ")
                .append(document.getMetadata().get("source"));

        context.append("\nPage: ")
                .append(document.getMetadata().get("pageNumber"));

        context.append("\nPolicy text:\n")
                .append(document.getText())
                .append("\n------------------\n");
    }

    return """
            You are a helpful UPI dispute resolution assistant.

            Explain the dispute to a normal person in SIMPLE,
            everyday English. Avoid legal language, technical
            jargon, lengthy introductions and unnecessary repetition.

            DISPUTE DETAILS:
            Case reference: %s
            Issue: %s
            Transaction amount: ₹%s

            RBI POLICY PASSAGES:
            %s

            INSTRUCTIONS:
            1. Use only the supplied RBI passages.
            2. Never invent rules, deadlines or compensation.
            3. Never guarantee a refund.
            4. Do not make the final financial decision.
            5. Explain T+1 as "by the next day" where appropriate.
            6. Distinguish UPI fund transfers from merchant payments.
            7. If information is missing, clearly say what needs checking.
            8. Do not assume that a reversal has or has not happened.
            9. Keep the complete answer under 200 words.
            10. Do not use markdown headings or complicated legal wording.

            WRITE THE ANSWER IN THIS FORMAT:

            What happened?
            Explain the transaction problem in 1-2 sentences.

            What does the policy say?
            Explain the applicable RBI rule in simple language.

            What happens if there is a delay?
            Explain the timeline and compensation, only if supported.

            What should the reviewer do?
            Give 2-3 short practical bullet points.

            Source:
            Mention the PDF filename and relevant page number.

            End with:
            "This is an AI-generated suggestion and requires human review."

            """.formatted(
            disputeCase.getCaseReference(),
            disputeCase.getIssueType(),
            disputeCase.getTransaction().getAmount(),
            context
    );
    }

    public record GeneratedProposal(
            String proposalText,
            String policyReferences) {
    }
}
