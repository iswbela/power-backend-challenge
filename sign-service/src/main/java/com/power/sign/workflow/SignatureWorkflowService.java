package com.power.sign.workflow;

import com.power.sign.audit.AuditService;
import com.power.sign.domain.enums.ContractStatus;
import com.power.sign.domain.enums.EventType;
import com.power.sign.domain.exception.ContractNotFoundException;
import com.power.sign.domain.exception.InvalidSignatureException;
import com.power.sign.domain.model.Contract;
import com.power.sign.domain.model.Participant;
import com.power.sign.repository.ContractRepository;
import com.power.sign.service.WebhookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SignatureWorkflowService {

    private final ContractRepository contractRepository;
    private final AuditService auditService;
    private final WebhookService webhookService;

    @Transactional
    public Contract sign(String contractId, String participantEmail) {
        Contract contract = loadWithParticipants(contractId);

        validateContractIsActive(contract);

        Participant current = contract.currentParticipant()
                .orElseThrow(() -> new InvalidSignatureException(
                        "Nenhum participante ativo encontrado para o contrato: " + contractId));

        if (!current.getEmail().equalsIgnoreCase(participantEmail)) {
            throw InvalidSignatureException.notCurrentParticipant(participantEmail);
        }

        current.sign();

        auditService.record(contract, EventType.PARTICIPANT_SIGNED, participantEmail,
                String.format("Participante '%s' assinou (ordem %d)", participantEmail, current.getSignatureOrder()));

        if (contract.allParticipantsSigned()) {
            contract.setStatus(ContractStatus.COMPLETED);
            Contract saved = contractRepository.save(contract);

            auditService.record(saved, EventType.CONTRACT_COMPLETED,
                    "Todos os participantes assinaram. Contrato finalizado.");

            webhookService.notifyCrmContractCompleted(saved);
            log.info("Contrato finalizado: contractId={}", contractId);
            return saved;
        }

        contract.setCurrentOrder(contract.getCurrentOrder() + 1);
        contract.setStatus(ContractStatus.IN_PROGRESS);
        Contract saved = contractRepository.save(contract);

        contract.currentParticipant().ifPresent(next -> {
            next.notified();
            auditService.record(saved, EventType.PARTICIPANT_NOTIFIED, next.getEmail(),
                    String.format("Participante '%s' notificado para assinar (ordem %d)", next.getEmail(), next.getSignatureOrder()));
        });

        contractRepository.save(saved);
        return saved;
    }

    @Transactional
    public Contract reject(String contractId, String participantEmail, String reason) {
        Contract contract = loadWithParticipants(contractId);

        validateContractIsActive(contract);

        Participant current = contract.currentParticipant()
                .orElseThrow(() -> new InvalidSignatureException(
                        "Nenhum participante ativo encontrado para o contrato: " + contractId));

        if (!current.getEmail().equalsIgnoreCase(participantEmail)) {
            throw InvalidSignatureException.notCurrentParticipant(participantEmail);
        }

        current.reject(reason);
        contract.setStatus(ContractStatus.CANCELLED);

        Contract saved = contractRepository.save(contract);

        auditService.record(saved, EventType.PARTICIPANT_REJECTED, participantEmail,
                String.format("Participante '%s' recusou: %s", participantEmail, reason));

        auditService.record(saved, EventType.CONTRACT_CANCELLED,
                "Contrato cancelado por recusa do participante: " + participantEmail);

        webhookService.notifyCrmContractCancelled(saved);

        log.warn("Contrato cancelado por recusa: contractId={}, participant={}", contractId, participantEmail);
        return saved;
    }

    @Transactional
    public Contract startFlow(Contract contract) {
        contract.setStatus(ContractStatus.IN_PROGRESS);

        contract.currentParticipant().ifPresent(first -> {
            first.notified();
            auditService.record(contract, EventType.PARTICIPANT_NOTIFIED, first.getEmail(),
                    String.format("Primeiro participante '%s' notificado para assinar", first.getEmail()));
        });

        return contractRepository.save(contract);
    }

    private Contract loadWithParticipants(String contractId) {
        return contractRepository.findByExternalIdWithParticipants(contractId)
                .orElseThrow(() -> new ContractNotFoundException(contractId));
    }

    private void validateContractIsActive(Contract contract) {
        if (!contract.isActive()) {
            throw InvalidSignatureException.contractNotActive(contract.getExternalId());
        }
    }
}
