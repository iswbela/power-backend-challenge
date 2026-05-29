package com.power.sign.controller.dto;

import com.power.sign.domain.enums.ContractStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Representação de um contrato de assinatura digital")
public record ContractResponse(
        String contractId,
        String proposalId,
        String title,
        String customerName,
        String customerEmail,
        BigDecimal totalAmount,
        ContractStatus status,
        Integer currentOrder,
        List<ParticipantResponse> participants,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
