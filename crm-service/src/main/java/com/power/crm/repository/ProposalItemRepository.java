package com.power.crm.repository;

import com.power.crm.domain.model.ProposalItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProposalItemRepository extends JpaRepository<ProposalItem, Long> {

    List<ProposalItem> findByProposalId(Long proposalId);

    Optional<ProposalItem> findByIdAndProposalExternalId(Long itemId, String proposalExternalId);
}
