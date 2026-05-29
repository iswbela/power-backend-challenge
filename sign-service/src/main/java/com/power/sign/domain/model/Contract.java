package com.power.sign.domain.model;

import com.power.sign.domain.enums.ContractStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "contracts")
@Getter
@Setter
@NoArgsConstructor
public class Contract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", nullable = false, unique = true, updatable = false, length = 36)
    private String externalId;

    @Column(name = "proposal_id", nullable = false, unique = true, length = 36)
    private String proposalId;

    @Column(nullable = false)
    private String title;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(name = "customer_email", nullable = false)
    private String customerEmail;

    @Column(name = "total_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ContractStatus status;

    @Column(name = "current_order", nullable = false)
    private Integer currentOrder;

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("signatureOrder ASC")
    private List<Participant> participants = new ArrayList<>();

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.externalId = UUID.randomUUID().toString();
        this.status = ContractStatus.PENDING;
        this.currentOrder = 1;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void addParticipant(Participant participant) {
        participant.setContract(this);
        this.participants.add(participant);
    }

    public java.util.Optional<Participant> currentParticipant() {
        return participants.stream()
                .filter(p -> p.getSignatureOrder().equals(this.currentOrder))
                .findFirst();
    }

    public boolean isCompleted() {
        return ContractStatus.COMPLETED.equals(this.status);
    }

    public boolean isCancelled() {
        return ContractStatus.CANCELLED.equals(this.status);
    }

    public boolean isActive() {
        return !isCompleted() && !isCancelled();
    }

    public boolean allParticipantsSigned() {
        return participants.stream()
                .allMatch(p -> com.power.sign.domain.enums.ParticipantStatus.SIGNED.equals(p.getStatus()));
    }

    public int totalParticipants() {
        return participants.size();
    }
}
