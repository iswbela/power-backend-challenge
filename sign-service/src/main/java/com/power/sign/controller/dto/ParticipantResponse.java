package com.power.sign.controller.dto;

import com.power.sign.domain.enums.ParticipantStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Participante do fluxo de assinatura")
public record ParticipantResponse(
        Long id,
        String name,
        String email,
        Integer signatureOrder,
        ParticipantStatus status,
        LocalDateTime signedAt,
        String rejectionReason
) {}
