package com.power.sign.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Payload recebido do CRM para criação de um contrato de assinatura")
public record CreateContractRequest(

        @Schema(description = "ID externo da proposta no CRM")
        @NotBlank(message = "O ID da proposta é obrigatório")
        String proposalId,

        @Schema(description = "Título do contrato")
        @NotBlank
        @Size(max = 255)
        String title,

        @Schema(description = "Nome do cliente")
        @NotBlank
        String customerName,

        @Schema(description = "E-mail do cliente")
        @NotBlank
        @Email
        String customerEmail,

        @Schema(description = "Valor total do contrato")
        @NotNull
        @DecimalMin("0.01")
        BigDecimal totalAmount,

        @Schema(description = "Lista de participantes com ordem de assinatura")
        @NotEmpty(message = "O contrato deve ter ao menos um participante")
        @Valid
        List<ParticipantRequest> participants
) {}
