package com.power.crm.controller.dto;

import com.power.crm.domain.enums.ProposalStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Representação de uma proposta comercial")
public record ProposalResponse(

        @Schema(description = "Identificador público da proposta")
        String id,

        String title,
        String customerName,
        String customerEmail,
        ProposalStatus status,
        BigDecimal totalAmount,
        String notes,

        @Schema(description = "ID do contrato no SIGN Service (preenchido após envio)")
        String contractId,

        List<ProposalItemResponse> items,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
