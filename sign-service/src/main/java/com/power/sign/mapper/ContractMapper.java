package com.power.sign.mapper;

import com.power.sign.controller.dto.*;
import com.power.sign.domain.model.Contract;
import com.power.sign.domain.model.ContractEvent;
import com.power.sign.domain.model.Participant;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ContractMapper {

    @Mapping(source = "externalId", target = "contractId")
    ContractResponse toResponse(Contract contract);

    ParticipantResponse toResponse(Participant participant);

    ContractEventResponse toResponse(ContractEvent event);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "externalId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "currentOrder", ignore = true)
    @Mapping(target = "participants", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Contract toEntity(CreateContractRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "contract", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "signedAt", ignore = true)
    @Mapping(target = "rejectionReason", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Participant toParticipant(ParticipantRequest request);
}
