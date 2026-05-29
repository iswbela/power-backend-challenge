package com.power.sign.domain.exception;

public class InvalidSignatureException extends RuntimeException {

    public InvalidSignatureException(String message) {
        super(message);
    }

    public static InvalidSignatureException notCurrentParticipant(String email) {
        return new InvalidSignatureException(
                "O participante '" + email + "' não é o atual assinante do contrato.");
    }

    public static InvalidSignatureException contractNotActive(String contractId) {
        return new InvalidSignatureException(
                "O contrato '" + contractId + "' não está em estado ativo para assinatura.");
    }
}
