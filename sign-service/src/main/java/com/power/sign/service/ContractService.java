package com.power.sign.service;

import com.power.sign.audit.AuditService;
import com.power.sign.controller.dto.CreateContractRequest;
import com.power.sign.controller.dto.SignContractRequest;
import com.power.sign.domain.enums.EventType;
import com.power.sign.domain.exception.ContractNotFoundException;
import com.power.sign.domain.model.Contract;
import com.power.sign.domain.model.Participant;
import com.power.sign.mapper.ContractMapper;
import com.power.sign.repository.ContractRepository;
import com.power.sign.workflow.SignatureWorkflowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContractService {

    private final ContractRepository contractRepository;
    private final ContractMapper contractMapper;
    private final AuditService auditService;
    private final SignatureWorkflowService workflowService;

    @Transactional(readOnly = true)
    public Contract findByExternalId(String contractId) {
        return contractRepository.findByExternalIdWithParticipants(contractId)
                .orElseThrow(() -> new ContractNotFoundException(contractId));
    }

    @Transactional(readOnly = true)
    public Page<Contract> findAll(Pageable pageable) {
        return contractRepository.findAll(pageable);
    }

    @Transactional
    public Contract create(CreateContractRequest request) {
        if (contractRepository.existsByProposalId(request.proposalId())) {
            throw new IllegalStateException(
                    "Já existe um contrato para a proposta: " + request.proposalId());
        }

        Contract contract = contractMapper.toEntity(request);

        List<Participant> participants = request.participants().stream()
                .map(contractMapper::toParticipant)
                .toList();

        participants.forEach(contract::addParticipant);

        Contract saved = contractRepository.save(contract);

        auditService.record(saved, EventType.CONTRACT_CREATED,
                String.format("Contrato criado a partir da proposta '%s' com %d participante(s)",
                        request.proposalId(), participants.size()));

        Contract started = workflowService.startFlow(saved);

        log.info("Contrato criado e fluxo iniciado: contractId={}, proposalId={}",
                started.getExternalId(), request.proposalId());

        return started;
    }

    @Transactional
    public Contract sign(String contractId, SignContractRequest request) {
        return workflowService.sign(contractId, request.participantEmail());
    }

    @Transactional
    public Contract reject(String contractId, SignContractRequest request) {
        return workflowService.reject(contractId, request.participantEmail(), request.rejectionReason());
    }

    @Transactional(readOnly = true)
    public List<com.power.sign.domain.model.ContractEvent> getAuditHistory(String contractId) {

        if (!contractRepository.findByExternalId(contractId).isPresent()) {
            throw new ContractNotFoundException(contractId);
        }
        return auditService.getHistory(contractId);
    }
}
