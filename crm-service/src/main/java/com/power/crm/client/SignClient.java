package com.power.crm.client;

import com.power.crm.client.dto.ContractResponse;
import com.power.crm.client.dto.CreateContractRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Slf4j
@Component
@RequiredArgsConstructor
public class SignClient {

    private final RestClient restClient;

    @Value("${sign.service.base-url}")
    private String signBaseUrl;

    public ContractResponse createContract(CreateContractRequest request) {
        log.info("Enviando proposta ao SIGN: proposalId={}", request.proposalId());

        try {
            ContractResponse response = restClient.post()
                    .uri(signBaseUrl + "/api/contracts")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(ContractResponse.class);

            log.info("Contrato criado no SIGN: contractId={}", response != null ? response.contractId() : "null");
            return response;

        } catch (RestClientException ex) {
            log.error("Falha ao comunicar com SIGN Service: proposalId={}, erro={}", request.proposalId(), ex.getMessage());
            throw new RuntimeException("Falha na comunicação com o serviço de assinatura. Tente novamente.", ex);
        }
    }
}
