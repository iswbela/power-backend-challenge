package com.power.sign.controller.dto;

import com.power.sign.domain.enums.EventType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Evento de auditoria do contrato")
public record ContractEventResponse(
        Long id,
        EventType eventType,
        String actorEmail,
        String description,
        LocalDateTime createdAt
) {}
