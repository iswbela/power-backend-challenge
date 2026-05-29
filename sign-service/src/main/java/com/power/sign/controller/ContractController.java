package com.power.sign.controller;

import com.power.sign.controller.dto.*;
import com.power.sign.mapper.ContractMapper;
import com.power.sign.service.ContractService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/contracts")
@RequiredArgsConstructor
@Tag(name = "Contracts", description = "Geração e fluxo de assinatura digital de contratos")
public class ContractController {

    private final ContractService contractService;
    private final ContractMapper contractMapper;

    @GetMapping
    @Operation(summary = "Listar contratos", description = "Retorna todos os contratos com paginação")
    @Parameter(name = "page", description = "Número da página (0-based)", in = ParameterIn.QUERY, schema = @Schema(type = "integer", defaultValue = "0"))
    @Parameter(name = "size", description = "Tamanho da página", in = ParameterIn.QUERY, schema = @Schema(type = "integer", defaultValue = "20"))
    @Parameter(name = "sort", description = "Ordenação: campo,direção (ex: createdAt,desc)", in = ParameterIn.QUERY, schema = @Schema(type = "string", example = "createdAt,desc"))
    public ResponseEntity<Page<ContractResponse>> listAll(
            @Parameter(hidden = true) @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(contractService.findAll(pageable).map(contractMapper::toResponse));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar contrato por ID")
    @ApiResponse(responseCode = "404", description = "Contrato não encontrado")
    public ResponseEntity<ContractResponse> findById(@PathVariable String id) {
        return ResponseEntity.ok(contractMapper.toResponse(contractService.findByExternalId(id)));
    }

    @GetMapping("/{id}/events")
    @Operation(
            summary = "Histórico de auditoria",
            description = "Retorna todos os eventos cronológicos do contrato, incluindo eventos de transações revertidas"
    )
    public ResponseEntity<List<ContractEventResponse>> getAuditHistory(@PathVariable String id) {
        List<ContractEventResponse> history = contractService.getAuditHistory(id)
                .stream()
                .map(contractMapper::toResponse)
                .toList();
        return ResponseEntity.ok(history);
    }

    @PostMapping
    @Operation(
            summary = "Criar contrato",
            description = "Chamado pelo CRM Service após aprovação da proposta. Cria o contrato e inicia o fluxo de assinaturas."
    )
    @ApiResponse(responseCode = "201", description = "Contrato criado e fluxo iniciado")
    public ResponseEntity<ContractResponse> create(@Valid @RequestBody CreateContractRequest request) {
        var contract = contractService.create(request);
        URI location = buildLocation(contract.getExternalId());
        return ResponseEntity.created(location).body(contractMapper.toResponse(contract));
    }

    @PostMapping("/{id}/sign")
    @Operation(
            summary = "Assinar contrato",
            description = "O participante atual assina o contrato. Apenas o participante da vez pode assinar."
    )
    @ApiResponse(responseCode = "409", description = "Conflito de concorrência — tente novamente")
    @ApiResponse(responseCode = "422", description = "Não é a vez deste participante ou contrato inativo")
    public ResponseEntity<ContractResponse> sign(
            @PathVariable String id,
            @Valid @RequestBody SignContractRequest request) {

        return ResponseEntity.ok(contractMapper.toResponse(contractService.sign(id, request)));
    }

    @PostMapping("/{id}/reject")
    @Operation(
            summary = "Recusar assinatura",
            description = "O participante recusa a assinatura. O contrato é imediatamente cancelado."
    )
    public ResponseEntity<ContractResponse> reject(
            @PathVariable String id,
            @Valid @RequestBody SignContractRequest request) {

        return ResponseEntity.ok(contractMapper.toResponse(contractService.reject(id, request)));
    }

    private URI buildLocation(String externalId) {
        return ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(externalId)
                .toUri();
    }
}
