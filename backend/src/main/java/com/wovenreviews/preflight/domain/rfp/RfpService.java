package com.wovenreviews.preflight.domain.rfp;

import com.wovenreviews.preflight.common.exception.ResourceNotFoundException;
import com.wovenreviews.preflight.domain.audit.AuditLogService;
import com.wovenreviews.preflight.domain.rfp.dto.CreateRfpRequest;
import com.wovenreviews.preflight.domain.user.UserRepository;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RfpService {

    private final RfpRepository rfpRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public RfpService(
            RfpRepository rfpRepository,
            UserRepository userRepository,
            AuditLogService auditLogService) {
        this.rfpRepository = rfpRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public Rfp createRfp(CreateRfpRequest request) {
        var creator = userRepository
                .findById(request.createdById())
                .orElseThrow(
                        () -> new ResourceNotFoundException("User not found: " + request.createdById()));

        Rfp rfp = new Rfp();
        rfp.setTitle(request.title());
        rfp.setDescription(request.description());
        rfp.setCustomerName(request.customerName());
        rfp.setCreatedBy(creator);
        rfp = rfpRepository.save(rfp);

        auditLogService.record(
                "RFP",
                rfp.getId(),
                "CREATED",
                creator.getId(),
                creator.getName(),
                Map.of("title", rfp.getTitle(), "customerName", rfp.getCustomerName()));
        return rfp;
    }

    @Transactional(readOnly = true)
    public List<Rfp> listRfps() {
        return rfpRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Rfp getRfp(UUID id) {
        return rfpRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RFP not found: " + id));
    }
}
