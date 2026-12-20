
package com.upi.disputeengine.deadline.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DeadlineScheduler {

    private final DeadlineEscalationService escalationService;

    public DeadlineScheduler(
            DeadlineEscalationService escalationService) {
        this.escalationService = escalationService;
    }

    @Scheduled(fixedRate = 60000)
    public void checkOverdueDeadlines() {

        int escalatedCount =
                escalationService.escalateOverdueDeadlines();

        if (escalatedCount > 0) {
            System.out.println(
                    "Automatically escalated "
                    + escalatedCount
                    + " overdue dispute(s).");
        }
    }
}
