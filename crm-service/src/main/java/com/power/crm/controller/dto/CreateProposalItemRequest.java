package com.power.crm.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Schema(description = "Item a ser adicionado à proposta")
public record CreateProposalItemRequest(

        @Schema(description = "Descrição do produto ou serviço", example = "Hora de consultoria técnica")
        @NotBlank(message = "A descrição é obrigatória")
        @Size(max = 500)
        String description,

        @Schema(description = "Quantidade", example = "10")
        @NotNull(message = "A quantidade é obrigatória")
        @Min(value = 1, message = "Quantidade mínima é 1")
        Integer quantity,

        @Schema(description = "Valor unitário", example = "250.00")
        @NotNull(message = "O valor unitário é obrigatório")
        @DecimalMin(value = "0.01", message = "Valor unitário deve ser maior que zero")
        BigDecimal unitPrice
) {}
