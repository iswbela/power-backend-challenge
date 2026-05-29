package com.power.sign.domain.model;

import com.power.sign.domain.enums.ParticipantStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "participants",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_participant_order",
        columnNames = {"contract_id", "signature_order"}
    )
)
@Getter
@Setter
@NoArgsConstructor
public class Participant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id", nullable = false)
    private Contract contract;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(name = "signature_order", nullable = false)
    private Integer signatureOrder;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ParticipantStatus status;

    @Column(name = "signed_at")
    private LocalDateTime signedAt;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.status = ParticipantStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void sign() {
        this.status = ParticipantStatus.SIGNED;
        this.signedAt = LocalDateTime.now();
    }

    public void reject(String reason) {
        this.status = ParticipantStatus.REJECTED;
        this.rejectionReason = reason;
    }

    public void notified() {
        this.status = ParticipantStatus.NOTIFIED;
    }

    public boolean isPending() {
        return ParticipantStatus.PENDING.equals(this.status)
                || ParticipantStatus.NOTIFIED.equals(this.status);
    }
}
