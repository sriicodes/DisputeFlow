
package com.upi.disputeengine.deadline.entity;

import com.upi.disputeengine.dispute.entity.DisputeCase;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "dispute_deadlines")
public class Deadline {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dispute_case_id", nullable = false, unique = true)
    private DisputeCase disputeCase;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime dueAt;

    private boolean escalated = false;

    public Deadline() {
    }

    public Deadline(
            DisputeCase disputeCase,
            LocalDateTime createdAt,
            LocalDateTime dueAt) {
        this.disputeCase = disputeCase;
        this.createdAt = createdAt;
        this.dueAt = dueAt;
        this.escalated = false;
    }

    public Long getId() {
        return id;
    }

    public DisputeCase getDisputeCase() {
        return disputeCase;
    }

    public void setDisputeCase(DisputeCase disputeCase) {
        this.disputeCase = disputeCase;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public void setDueAt(LocalDateTime dueAt) {
        this.dueAt = dueAt;
    }

    public boolean isEscalated() {
        return escalated;
    }

    public void setEscalated(boolean escalated) {
        this.escalated = escalated;
    }
}
