package com.power.crm.repository;

import com.power.crm.domain.enums.ProposalStatus;
import com.power.crm.domain.model.Proposal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProposalRepository extends JpaRepository<Proposal, Long> {

    Optional<Proposal> findByExternalId(String externalId);

    Page<Proposal> findByStatus(ProposalStatus status, Pageable pageable);

    Page<Proposal> findByCustomerEmailIgnoreCase(String customerEmail, Pageable pageable);

    @Query("SELECT p FROM Proposal p LEFT JOIN FETCH p.items WHERE p.externalId = :externalId")
    Optional<Proposal> findByExternalIdWithItems(@Param("externalId") String externalId);

    boolean existsByExternalId(String externalId);
}
