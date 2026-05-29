package com.power.crm.client.dto;

import com.power.crm.domain.model.Proposal;

import java.math.BigDecimal;
import java.util.List;

public record CreateContractRequest(
        String proposalId,
        String title,
        String customerName,
        String customerEmail,
        BigDecimal totalAmount,
        List<ParticipantRequest> participants
) {

    public static CreateContractRequest from(Proposal proposal, List<ParticipantRequest> participants) {
        return new CreateContractRequest(
                proposal.getExternalId(),
                proposal.getTitle(),
                proposal.getCustomerName(),
                proposal.getCustomerEmail(),
                proposal.getTotalAmount(),
                participants
        );
    }
}
