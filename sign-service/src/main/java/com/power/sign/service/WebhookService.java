package com.power.sign.service;

import com.power.sign.domain.model.Contract;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebhookService {

    private final RestClient restClient;

    @Value("${crm.service.base-url}")
    private String crmBaseUrl;

    @Async("taskExecutor")
    public void notifyCrmContractCompleted(Contract contract) {
        sendCallback(contract, "CONTRACT_SIGNED",
                "Todos os participantes assinaram. Contrato concluído.");
    }

    @Async("taskExecutor")
    public void notifyCrmContractCancelled(Contract contract) {
        sendCallback(contract, "CONTRACT_CANCELLED",
                "Contrato cancelado por recusa de participante.");
    }

    private void sendCallback(Contract contract, String status, String message) {
        String callbackUrl = crmBaseUrl + "/api/proposals/callbacks/contract-status";

        Map<String, String> payload = Map.of(
                "proposalId", contract.getProposalId(),
                "contractId", contract.getExternalId(),
                "newStatus", status,
                "message", message
        );

        try {
            log.info("Enviando callback ao CRM: proposalId={}, status={}", contract.getProposalId(), status);

            restClient.post()
                    .uri(callbackUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

            log.info("Callback enviado com sucesso ao CRM: proposalId={}", contract.getProposalId());

        } catch (RestClientException ex) {

            log.error("Falha ao enviar callback ao CRM: proposalId={}, erro={}",
                    contract.getProposalId(), ex.getMessage());
        }
    }
}
