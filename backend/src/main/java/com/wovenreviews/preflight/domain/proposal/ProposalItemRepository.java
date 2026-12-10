package com.wovenreviews.preflight.domain.proposal;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProposalItemRepository extends JpaRepository<ProposalItem, UUID> {}
