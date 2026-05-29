package com.power.sign.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Requisição de assinatura ou recusa de um participante")
public record SignContractRequest(

        @Schema(description = "E-mail do participante que está assinando/recusando")
        @NotBlank(message = "O e-mail do participante é obrigatório")
        @Email(message = "E-mail inválido")
        String participantEmail,

        @Schema(description = "Motivo da recusa (obrigatório apenas na recusa)")
        String rejectionReason
) {}
