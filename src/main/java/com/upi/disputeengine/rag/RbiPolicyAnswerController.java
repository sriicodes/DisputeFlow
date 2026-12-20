package com.upi.disputeengine.rag;

import com.upi.disputeengine.rag.service.RbiPolicyAnswerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/rag")
public class RbiPolicyAnswerController {

    private final RbiPolicyAnswerService answerService;

    public RbiPolicyAnswerController(
            RbiPolicyAnswerService answerService) {
        this.answerService = answerService;
    }

    @GetMapping("/answer")
    public Map<String, String> getPolicyAnswer(
            @RequestParam String question) {

        String answer =
                answerService.generatePolicyAnswer(question);

        return Map.of("answer", answer);
    }
}