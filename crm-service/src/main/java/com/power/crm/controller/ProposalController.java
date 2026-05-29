package com.power.crm.controller;

import com.power.crm.client.dto.ParticipantRequest;
import com.power.crm.controller.dto.*;
import com.power.crm.domain.enums.ProposalStatus;
import com.power.crm.mapper.ProposalMapper;
import com.power.crm.service.ProposalService;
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
@RequestMapping("/proposals")
@RequiredArgsConstructor
@Tag(name = "Proposals", description = "Gerenciamento de propostas comerciais")
public class ProposalController {

    private final ProposalService proposalService;
    private final ProposalMapper proposalMapper;

    @GetMapping
    @Operation(summary = "Listar propostas", description = "Retorna todas as propostas com paginação. Filtre por status e/ou email do cliente.")
    @Parameter(name = "page", description = "Número da página (0-based)", in = ParameterIn.QUERY, schema = @Schema(type = "integer", defaultValue = "0"))
    @Parameter(name = "size", description = "Tamanho da página", in = ParameterIn.QUERY, schema = @Schema(type = "integer", defaultValue = "20"))
    @Parameter(name = "sort", description = "Ordenação: campo,direção (ex: createdAt,desc)", in = ParameterIn.QUERY, schema = @Schema(type = "string", example = "createdAt,desc"))
    public ResponseEntity<Page<ProposalResponse>> listAll(
            @Parameter(description = "Filtrar por status") @RequestParam(required = false) ProposalStatus status,
            @Parameter(description = "Filtrar por email do cliente") @RequestParam(required = false) String customerEmail,
            @Parameter(hidden = true) @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {

        Page<ProposalResponse> result;

        if (customerEmail != null) {
            result = proposalService.findByCustomerEmail(customerEmail, pageable).map(proposalMapper::toResponse);
        } else if (status != null) {
            result = proposalService.findByStatus(status, pageable).map(proposalMapper::toResponse);
        } else {
            result = proposalService.findAll(pageable).map(proposalMapper::toResponse);
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar proposta por ID")
    @ApiResponse(responseCode = "404", description = "Proposta não encontrada")
    public ResponseEntity<ProposalResponse> findById(@PathVariable String id) {
        return ResponseEntity.ok(proposalMapper.toResponse(proposalService.findByExternalId(id)));
    }

    @PostMapping
    @Operation(summary = "Criar proposta", description = "Cria uma nova proposta no status DRAFT")
    @ApiResponse(responseCode = "201", description = "Proposta criada com sucesso")
    public ResponseEntity<ProposalResponse> create(@Valid @RequestBody CreateProposalRequest request) {
        var proposal = proposalService.create(request);
        URI location = buildLocation(proposal.getExternalId());
        return ResponseEntity.created(location).body(proposalMapper.toResponse(proposal));
    }

    @PostMapping("/{id}/items")
    @Operation(summary = "Adicionar item à proposta")
    public ResponseEntity<ProposalResponse> addItem(
            @PathVariable String id,
            @Valid @RequestBody CreateProposalItemRequest request) {

        return ResponseEntity.ok(proposalMapper.toResponse(proposalService.addItem(id, request)));
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "Submeter para revisão", description = "Muda status de DRAFT para PENDING_REVIEW")
    public ResponseEntity<ProposalResponse> submit(@PathVariable String id) {
        return ResponseEntity.ok(proposalMapper.toResponse(proposalService.submitForReview(id)));
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Aprovar proposta", description = "Muda status de PENDING_REVIEW para APPROVED")
    public ResponseEntity<ProposalResponse> approve(@PathVariable String id) {
        return ResponseEntity.ok(proposalMapper.toResponse(proposalService.approve(id)));
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "Rejeitar proposta", description = "Muda status de PENDING_REVIEW para REJECTED")
    public ResponseEntity<ProposalResponse> reject(@PathVariable String id) {
        return ResponseEntity.ok(proposalMapper.toResponse(proposalService.reject(id)));
    }

    @PostMapping("/{id}/send-to-sign")
    @Operation(
            summary = "Enviar ao SIGN",
            description = "Envia a proposta aprovada ao SIGN Service para geração e coleta de assinaturas do contrato"
    )
    public ResponseEntity<ProposalResponse> sendToSign(
            @PathVariable String id,
            @Valid @RequestBody List<@Valid ParticipantRequest> participants) {

        return ResponseEntity.ok(proposalMapper.toResponse(proposalService.sendToSign(id, participants)));
    }

    @PostMapping("/callbacks/contract-status")
    @Operation(
            summary = "Receber callback do SIGN",
            description = "Endpoint interno chamado assincronamente pelo SIGN Service para atualizar o status do contrato/proposta"
    )
    public ResponseEntity<Void> contractStatusCallback(
            @Valid @RequestBody ContractStatusCallbackRequest request) {

        proposalService.handleContractCallback(request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/items/{itemId}")
    @Operation(summary = "Remover item da proposta")
    public ResponseEntity<ProposalResponse> removeItem(
            @PathVariable String id,
            @PathVariable Long itemId) {

        return ResponseEntity.ok(proposalMapper.toResponse(proposalService.removeItem(id, itemId)));
    }

    private URI buildLocation(String externalId) {
        return ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(externalId)
                .toUri();
    }
}
