package com.power.crm.controller.dto;

import com.power.crm.domain.enums.ProposalStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Callback do SIGN Service com atualização de status do contrato")
public record ContractStatusCallbackRequest(

        @Schema(description = "ID externo da proposta no CRM")
        @NotBlank(message = "O ID da proposta é obrigatório")
        String proposalId,

        @Schema(description = "ID do contrato no SIGN")
        @NotBlank(message = "O ID do contrato é obrigatório")
        String contractId,

        @Schema(description = "Novo status a ser refletido na proposta")
        @NotNull(message = "O status é obrigatório")
        ProposalStatus newStatus,

        @Schema(description = "Mensagem descritiva sobre o evento")
        String message
) {}
