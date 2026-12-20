
package com.upi.disputeengine.deadline.controller;

import com.upi.disputeengine.deadline.entity.Deadline;
import com.upi.disputeengine.deadline.service.DeadlineEscalationService;
import com.upi.disputeengine.deadline.service.DeadlineService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/deadlines")
public class DeadlineController {

    private final DeadlineService deadlineService;
    private final DeadlineEscalationService escalationService;

    public DeadlineController(
            DeadlineService deadlineService,
            DeadlineEscalationService escalationService) {

        this.deadlineService = deadlineService;
        this.escalationService = escalationService;
    }

    @GetMapping("/overdue")
    public List<Deadline> getOverdueDeadlines() {
        return deadlineService.getOverdueDeadlines();
    }

    @PostMapping("/escalate")
    public Map<String, Object> escalateOverdueDeadlines() {

        int escalatedCount =
                escalationService.escalateOverdueDeadlines();

        return Map.of(
                "message", "Overdue deadline escalation check completed.",
                "escalatedCount", escalatedCount
        );
    }
}
