package com.power.crm.service;

import com.power.crm.client.SignClient;
import com.power.crm.client.dto.CreateContractRequest;
import com.power.crm.client.dto.ParticipantRequest;
import com.power.crm.controller.dto.ContractStatusCallbackRequest;
import com.power.crm.controller.dto.CreateProposalItemRequest;
import com.power.crm.controller.dto.CreateProposalRequest;
import com.power.crm.domain.enums.ProposalStatus;
import com.power.crm.domain.exception.InvalidProposalTransitionException;
import com.power.crm.domain.exception.ProposalNotFoundException;
import com.power.crm.domain.exception.ProposalNotEditableException;
import com.power.crm.domain.model.Proposal;
import com.power.crm.domain.model.ProposalItem;
import com.power.crm.mapper.ProposalMapper;
import com.power.crm.repository.ProposalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProposalService {

    private final ProposalRepository proposalRepository;
    private final ProposalMapper proposalMapper;
    private final SignClient signClient;

    @Transactional(readOnly = true)
    public Proposal findByExternalId(String externalId) {
        return proposalRepository.findByExternalIdWithItems(externalId)
                .orElseThrow(() -> new ProposalNotFoundException(externalId));
    }

    @Transactional(readOnly = true)
    public Page<Proposal> findAll(Pageable pageable) {
        return proposalRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Proposal> findByStatus(ProposalStatus status, Pageable pageable) {
        return proposalRepository.findByStatus(status, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Proposal> findByCustomerEmail(String customerEmail, Pageable pageable) {
        return proposalRepository.findByCustomerEmailIgnoreCase(customerEmail, pageable);
    }

    @Transactional
    public Proposal create(CreateProposalRequest request) {
        Proposal proposal = proposalMapper.toEntity(request);

        request.items().forEach(itemRequest -> {
            ProposalItem item = proposalMapper.toEntity(itemRequest);
            proposal.addItem(item);
        });

        Proposal saved = proposalRepository.save(proposal);
        log.info("Proposta criada: externalId={}, cliente={}", saved.getExternalId(), saved.getCustomerEmail());
        return saved;
    }

    @Transactional
    public Proposal addItem(String externalId, CreateProposalItemRequest request) {
        Proposal proposal = findByExternalId(externalId);

        if (!proposal.isEditable()) {
            throw new ProposalNotEditableException(externalId, proposal.getStatus());
        }

        ProposalItem item = proposalMapper.toEntity(request);
        proposal.addItem(item);

        return proposalRepository.save(proposal);
    }

    @Transactional
    public Proposal removeItem(String externalId, Long itemId) {
        Proposal proposal = findByExternalId(externalId);

        if (!proposal.isEditable()) {
            throw new ProposalNotEditableException(externalId, proposal.getStatus());
        }

        proposal.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .ifPresent(proposal::removeItem);

        return proposalRepository.save(proposal);
    }

    @Transactional
    public Proposal submitForReview(String externalId) {
        Proposal proposal = findByExternalId(externalId);
        validateTransition(proposal, ProposalStatus.DRAFT, ProposalStatus.PENDING_REVIEW);

        if (proposal.getItems().isEmpty()) {
            throw new IllegalStateException("Não é possível submeter uma proposta sem itens.");
        }

        proposal.setStatus(ProposalStatus.PENDING_REVIEW);
        return proposalRepository.save(proposal);
    }

    @Transactional
    public Proposal approve(String externalId) {
        Proposal proposal = findByExternalId(externalId);
        validateTransition(proposal, ProposalStatus.PENDING_REVIEW, ProposalStatus.APPROVED);
        proposal.setStatus(ProposalStatus.APPROVED);
        return proposalRepository.save(proposal);
    }

    @Transactional
    public Proposal reject(String externalId) {
        Proposal proposal = findByExternalId(externalId);
        validateTransition(proposal, ProposalStatus.PENDING_REVIEW, ProposalStatus.REJECTED);
        proposal.setStatus(ProposalStatus.REJECTED);
        return proposalRepository.save(proposal);
    }

    @Transactional
    public Proposal sendToSign(String externalId, List<ParticipantRequest> participants) {
        Proposal proposal = findByExternalId(externalId);

        if (!proposal.isReadyToSend()) {
            throw new InvalidProposalTransitionException(proposal.getStatus(), ProposalStatus.CONTRACT_SENT);
        }

        try {
            var contractRequest = CreateContractRequest.from(proposal, participants);
            var contractResponse = signClient.createContract(contractRequest);

            proposal.setContractId(contractResponse.contractId());
            proposal.setStatus(ProposalStatus.CONTRACT_SENT);

            Proposal saved = proposalRepository.save(proposal);
            log.info("Contrato gerado: proposalId={}, contractId={}", externalId, contractResponse.contractId());
            return saved;

        } catch (ObjectOptimisticLockingFailureException ex) {
            log.warn("Conflito de concorrência ao enviar proposta ao SIGN: externalId={}", externalId);
            throw new IllegalStateException("A proposta foi modificada por outro processo. Tente novamente.", ex);
        }
    }

    @Transactional
    public void handleContractCallback(ContractStatusCallbackRequest callback) {
        log.info("Callback recebido do SIGN: proposalId={}, newStatus={}", callback.proposalId(), callback.newStatus());

        Proposal proposal = proposalRepository.findByExternalId(callback.proposalId())
                .orElseThrow(() -> new ProposalNotFoundException(callback.proposalId()));

        proposal.setStatus(callback.newStatus());
        proposalRepository.save(proposal);

        log.info("Status atualizado via callback: proposalId={}, status={}", callback.proposalId(), callback.newStatus());
    }

    private void validateTransition(Proposal proposal, ProposalStatus expected, ProposalStatus target) {
        if (!expected.equals(proposal.getStatus())) {
            throw new InvalidProposalTransitionException(proposal.getStatus(), target);
        }
    }
}
