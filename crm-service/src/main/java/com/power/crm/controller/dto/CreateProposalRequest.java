package com.power.crm.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Dados para criação de uma nova proposta comercial")
public record CreateProposalRequest(

        @Schema(description = "Título da proposta", example = "Proposta de Consultoria Q3 2024")
        @NotBlank(message = "O título é obrigatório")
        @Size(max = 255, message = "Título deve ter no máximo 255 caracteres")
        String title,

        @Schema(description = "Nome do cliente", example = "Empresa ACME Ltda")
        @NotBlank(message = "O nome do cliente é obrigatório")
        @Size(max = 255)
        String customerName,

        @Schema(description = "E-mail do cliente", example = "contato@acme.com.br")
        @NotBlank(message = "O e-mail do cliente é obrigatório")
        @Email(message = "E-mail inválido")
        String customerEmail,

        @Schema(description = "Observações gerais sobre a proposta")
        @Size(max = 2000)
        String notes,

        @Schema(description = "Itens da proposta (opcional na criação)")
        @Valid
        List<CreateProposalItemRequest> items
) {
    public CreateProposalRequest {
        if (items == null) items = new ArrayList<>();
    }
}
