package com.power.sign.repository;

import com.power.sign.domain.model.ContractEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContractEventRepository extends JpaRepository<ContractEvent, Long> {

    List<ContractEvent> findByContractExternalIdOrderByCreatedAtAsc(String contractExternalId);

    List<ContractEvent> findByContractIdOrderByCreatedAtAsc(Long contractId);
}
