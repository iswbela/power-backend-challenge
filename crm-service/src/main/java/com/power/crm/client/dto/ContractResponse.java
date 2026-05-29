package com.power.crm.client.dto;

public record ContractResponse(
        String contractId,
        String status,
        String message
) {}
