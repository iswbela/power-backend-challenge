package com.power.sign.audit;

import com.power.sign.domain.enums.EventType;
import com.power.sign.domain.model.Contract;
import com.power.sign.domain.model.ContractEvent;
import com.power.sign.repository.ContractEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final ContractEventRepository eventRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ContractEvent record(Contract contract, EventType eventType, String actorEmail, String description) {
        ContractEvent event = ContractEvent.of(contract, eventType, actorEmail, description);
        ContractEvent saved = eventRepository.save(event);

        log.info("Evento auditado: contractId={}, type={}, actor={}",
                contract.getExternalId(), eventType, actorEmail);

        return saved;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ContractEvent record(Contract contract, EventType eventType, String description) {
        return record(contract, eventType, "system", description);
    }

    @Transactional(readOnly = true)
    public List<ContractEvent> getHistory(String contractExternalId) {
        return eventRepository.findByContractExternalIdOrderByCreatedAtAsc(contractExternalId);
    }
}
