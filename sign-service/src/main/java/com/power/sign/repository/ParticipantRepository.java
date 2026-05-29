package com.power.sign.repository;

import com.power.sign.domain.model.Participant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipantRepository extends JpaRepository<Participant, Long> {

    List<Participant> findByContractIdOrderBySignatureOrderAsc(Long contractId);

    Optional<Participant> findByContractExternalIdAndEmail(String contractExternalId, String email);

    Optional<Participant> findByContractIdAndSignatureOrder(Long contractId, Integer order);
}
