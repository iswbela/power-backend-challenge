package com.power.crm.domain.exception;

import com.power.crm.domain.enums.ProposalStatus;

public class ProposalNotEditableException extends RuntimeException {

    public ProposalNotEditableException(String externalId, ProposalStatus currentStatus) {
        super(String.format(
                "Proposta '%s' não pode ser editada no status atual: %s",
                externalId, currentStatus
        ));
    }
}
