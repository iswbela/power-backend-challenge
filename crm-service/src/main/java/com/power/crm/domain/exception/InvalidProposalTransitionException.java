package com.power.crm.domain.exception;

import com.power.crm.domain.enums.ProposalStatus;

public class InvalidProposalTransitionException extends RuntimeException {

    public InvalidProposalTransitionException(ProposalStatus from, ProposalStatus to) {
        super(String.format("Transição de status inválida: %s → %s", from, to));
    }
}
