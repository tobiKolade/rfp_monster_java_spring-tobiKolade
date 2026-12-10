package com.wovenreviews.preflight.domain.rfp;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RfpRepository extends JpaRepository<Rfp, UUID> {}
