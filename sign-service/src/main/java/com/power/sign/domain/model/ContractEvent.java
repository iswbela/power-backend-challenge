package com.power.sign.domain.model;

import com.power.sign.domain.enums.EventType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "contract_events")
@Getter
@Setter
@NoArgsConstructor
public class ContractEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id", nullable = false)
    private Contract contract;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 100)
    private EventType eventType;

    @Column(name = "actor_email", length = 255)
    private String actorEmail;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public static ContractEvent of(Contract contract, EventType type, String actorEmail, String description) {
        ContractEvent event = new ContractEvent();
        event.setContract(contract);
        event.setEventType(type);
        event.setActorEmail(actorEmail);
        event.setDescription(description);
        return event;
    }
}
