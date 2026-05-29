package com.power.crm.mapper;

import com.power.crm.controller.dto.*;
import com.power.crm.domain.model.Proposal;
import com.power.crm.domain.model.ProposalItem;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProposalMapper {

    @Mapping(source = "externalId", target = "id")
    ProposalResponse toResponse(Proposal proposal);

    ProposalItemResponse toResponse(ProposalItem item);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "externalId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "totalAmount", ignore = true)
    @Mapping(target = "contractId", ignore = true)
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Proposal toEntity(CreateProposalRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "proposal", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    ProposalItem toEntity(CreateProposalItemRequest request);
}
