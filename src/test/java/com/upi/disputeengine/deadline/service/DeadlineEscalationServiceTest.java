
package com.upi.disputeengine.deadline.service;

import com.upi.disputeengine.deadline.entity.Deadline;
import com.upi.disputeengine.deadline.repository.DeadlineRepository;
import com.upi.disputeengine.dispute.entity.DisputeCase;
import com.upi.disputeengine.dispute.entity.DisputeCaseStatus;
import com.upi.disputeengine.dispute.service.DisputeCaseService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DeadlineEscalationServiceTest {

    private DeadlineRepository deadlineRepository;
    private DisputeCaseService disputeCaseService;
    private DeadlineEscalationService escalationService;

    @BeforeEach
    void setUp() {
        deadlineRepository = mock(DeadlineRepository.class);
        disputeCaseService = mock(DisputeCaseService.class);

        escalationService = new DeadlineEscalationService(
                deadlineRepository,
                disputeCaseService
        );
    }

    private Deadline createOverdueDeadline(DisputeCaseStatus status) {
        Deadline deadline = mock(Deadline.class);
        DisputeCase disputeCase = mock(DisputeCase.class);

        when(deadline.getDisputeCase()).thenReturn(disputeCase);
        when(disputeCase.getStatus()).thenReturn(status);
        when(disputeCase.getCaseReference()).thenReturn("CASE-TEST001");

        return deadline;
    }

    private void returnOverdueDeadline(Deadline deadline) {
        when(deadlineRepository
                .findByEscalatedFalseAndDueAtBefore(any(LocalDateTime.class)))
                .thenReturn(List.of(deadline));
    }

    @Test
    void shouldEscalateOverdueOpenCase() {
        Deadline deadline =
                createOverdueDeadline(DisputeCaseStatus.OPEN);

        returnOverdueDeadline(deadline);

        int result = escalationService.escalateOverdueDeadlines();

        assertEquals(1, result);

        verify(disputeCaseService).updateStatus(
                "CASE-TEST001",
                DisputeCaseStatus.ESCALATED
        );
        verify(deadline).setEscalated(true);
        verify(deadlineRepository).save(deadline);
    }

    @Test
    void shouldEscalateOverdueInvestigatingCase() {
        Deadline deadline =
                createOverdueDeadline(DisputeCaseStatus.INVESTIGATING);

        returnOverdueDeadline(deadline);

        int result = escalationService.escalateOverdueDeadlines();

        assertEquals(1, result);

        verify(disputeCaseService).updateStatus(
                "CASE-TEST001",
                DisputeCaseStatus.ESCALATED
        );
        verify(deadline).setEscalated(true);
    }

    @Test
    void shouldEscalateOverdueActionProposedCase() {
        Deadline deadline =
                createOverdueDeadline(DisputeCaseStatus.ACTION_PROPOSED);

        returnOverdueDeadline(deadline);

        int result = escalationService.escalateOverdueDeadlines();

        assertEquals(1, result);

        verify(disputeCaseService).updateStatus(
                "CASE-TEST001",
                DisputeCaseStatus.ESCALATED
        );
        verify(deadline).setEscalated(true);
    }


    @Test
    void shouldEscalateOverdueResolutionPendingCase() {
        Deadline deadline =
                createOverdueDeadline(DisputeCaseStatus.RESOLUTION_PENDING);

        returnOverdueDeadline(deadline);

        int result = escalationService.escalateOverdueDeadlines();

        assertEquals(1, result);
        verify(disputeCaseService).updateStatus(
                "CASE-TEST001",
                DisputeCaseStatus.ESCALATED
        );
        verify(deadline).setEscalated(true);
        verify(deadlineRepository).save(deadline);
    }

    @Test
    void shouldNotEscalateResolvedCase() {
        Deadline deadline =
                createOverdueDeadline(DisputeCaseStatus.RESOLVED);

        returnOverdueDeadline(deadline);

        int result = escalationService.escalateOverdueDeadlines();

        assertEquals(0, result);

        verify(disputeCaseService, never()).updateStatus(
                any(String.class),
                any(DisputeCaseStatus.class)
        );
        verify(deadlineRepository, never()).save(deadline);
    }

    @Test
    void shouldReturnZeroWhenNoOverdueDeadlinesExist() {
        when(deadlineRepository
                .findByEscalatedFalseAndDueAtBefore(any(LocalDateTime.class)))
                .thenReturn(List.of());

        int result = escalationService.escalateOverdueDeadlines();

        assertEquals(0, result);
        verifyNoInteractions(disputeCaseService);
    }

    @Test
    void shouldIgnoreAlreadyEscalatedDeadlines() {
        // The repository query only returns deadlines
        // where escalated = false.
        when(deadlineRepository
                .findByEscalatedFalseAndDueAtBefore(any(LocalDateTime.class)))
                .thenReturn(List.of());

        int result = escalationService.escalateOverdueDeadlines();

        assertEquals(0, result);
        verifyNoInteractions(disputeCaseService);
    }
    @Test
void shouldNotEscalateRejectedCase() {
    Deadline deadline =
            createOverdueDeadline(DisputeCaseStatus.REJECTED);

    returnOverdueDeadline(deadline);

    int result = escalationService.escalateOverdueDeadlines();

    assertEquals(0, result);

    verify(disputeCaseService, never()).updateStatus(
            any(String.class),
            any(DisputeCaseStatus.class)
    );

    verify(deadlineRepository, never()).save(deadline);
}
}
