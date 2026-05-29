package com.power.sign.repository;

import com.power.sign.domain.enums.ContractStatus;
import com.power.sign.domain.model.Contract;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ContractRepository extends JpaRepository<Contract, Long> {

    Optional<Contract> findByExternalId(String externalId);

    Optional<Contract> findByProposalId(String proposalId);

    @Query("SELECT c FROM Contract c LEFT JOIN FETCH c.participants WHERE c.externalId = :externalId")
    Optional<Contract> findByExternalIdWithParticipants(@Param("externalId") String externalId);

    Page<Contract> findByStatus(ContractStatus status, Pageable pageable);

    boolean existsByProposalId(String proposalId);
}
