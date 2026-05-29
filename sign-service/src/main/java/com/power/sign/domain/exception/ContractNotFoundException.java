package com.power.sign.domain.exception;

public class ContractNotFoundException extends RuntimeException {

    public ContractNotFoundException(String contractId) {
        super("Contrato não encontrado: " + contractId);
    }
}
