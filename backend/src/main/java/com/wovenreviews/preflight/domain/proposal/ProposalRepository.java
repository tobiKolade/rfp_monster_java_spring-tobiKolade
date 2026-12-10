package com.wovenreviews.preflight.domain.proposal;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProposalRepository extends JpaRepository<Proposal, UUID> {

    List<Proposal> findByRfpId(UUID rfpId);
}
