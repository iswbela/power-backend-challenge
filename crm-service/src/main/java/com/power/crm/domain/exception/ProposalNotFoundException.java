package com.power.crm.domain.exception;

public class ProposalNotFoundException extends RuntimeException {

    public ProposalNotFoundException(String externalId) {
        super("Proposta não encontrada: " + externalId);
    }
}
