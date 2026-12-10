package com.wovenreviews.preflight.domain.proposal;

import com.wovenreviews.preflight.common.exception.InvalidStateException;
import com.wovenreviews.preflight.common.exception.ResourceNotFoundException;
import com.wovenreviews.preflight.domain.audit.AuditLogService;
import com.wovenreviews.preflight.domain.proposal.dto.AddProposalItemRequest;
import com.wovenreviews.preflight.domain.proposal.dto.CreateProposalRequest;
import com.wovenreviews.preflight.domain.rfp.RfpRepository;
import com.wovenreviews.preflight.domain.user.User;
import com.wovenreviews.preflight.domain.user.UserRepository;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProposalService {

    /**
     * Finance's threshold (from Dana, VP Sales): any line-item discount at or above this
     * percentage requires a manager to approve the proposal before it goes to the customer.
     */
    static final BigDecimal APPROVAL_THRESHOLD = new BigDecimal("0.2000");

    private final ProposalRepository proposalRepository;
    private final RfpRepository rfpRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public ProposalService(
            ProposalRepository proposalRepository,
            RfpRepository rfpRepository,
            UserRepository userRepository,
            AuditLogService auditLogService) {
        this.proposalRepository = proposalRepository;
        this.rfpRepository = rfpRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    // ── Retrieval ──────────────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Proposal getProposal(UUID id) {
        return proposalRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proposal not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Proposal> listByRfp(UUID rfpId) {
        return proposalRepository.findByRfpId(rfpId);
    }

    // ── Creation ───────────────────────────────────────────────────────────────────────────

    @Transactional
    public Proposal createProposal(CreateProposalRequest request) {
        var rfp = rfpRepository
                .findById(request.rfpId())
                .orElseThrow(() -> new ResourceNotFoundException("RFP not found: " + request.rfpId()));
        var creator = resolveUser(request.createdById());

        Proposal proposal = new Proposal();
        proposal.setRfp(rfp);
        proposal.setCreatedBy(creator);
        proposal = proposalRepository.save(proposal);

        auditLogService.record(
                "PROPOSAL",
                proposal.getId(),
                "CREATED",
                creator.getId(),
                creator.getName(),
                Map.of("rfpId", rfp.getId().toString(), "rfpTitle", rfp.getTitle()));
        return proposal;
    }

    // ── Item management ────────────────────────────────────────────────────────────────────

    @Transactional
    public Proposal addItem(UUID proposalId, UUID actorId, AddProposalItemRequest request) {
        Proposal proposal = loadEditable(proposalId);
        var actor = resolveUser(actorId);

        ProposalItem item = new ProposalItem();
        item.setProposal(proposal);
        item.setDescription(request.description());
        item.setUnitPrice(request.unitPrice());
        item.setQuantity(request.quantity());
        item.setDiscountPct(request.discountPct());
        proposal.getItems().add(item);
        proposal = proposalRepository.save(proposal);

        auditLogService.record(
                "PROPOSAL",
                proposalId,
                "ITEM_ADDED",
                actor.getId(),
                actor.getName(),
                Map.of(
                        "description", request.description(),
                        "unitPrice", request.unitPrice().toPlainString(),
                        "discountPct", request.discountPct().toPlainString()));
        return proposal;
    }

    @Transactional
    public Proposal removeItem(UUID proposalId, UUID itemId, UUID actorId) {
        Proposal proposal = loadEditable(proposalId);
        var actor = resolveUser(actorId);

        ProposalItem item = proposal.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Item not found: " + itemId));

        proposal.getItems().remove(item);
        proposal = proposalRepository.save(proposal);

        auditLogService.record(
                "PROPOSAL",
                proposalId,
                "ITEM_REMOVED",
                actor.getId(),
                actor.getName(),
                Map.of("description", item.getDescription()));
        return proposal;
    }

    // ── Approval workflow ──────────────────────────────────────────────────────────────────

    /**
     * Submits a proposal for delivery to the customer.
     *
     * <p><b>Approval gate:</b> if any line item carries a discount ≥ 20%, the proposal moves to
     * {@link ProposalStatus#PENDING_APPROVAL} and must be signed off by a manager before it
     * reaches the customer. Otherwise it goes straight to {@link ProposalStatus#SUBMITTED}.
     *
     * <p>Callers can inspect {@code proposal.getStatus()} in the returned object to know which
     * path was taken.
     */
    @Transactional
    public Proposal submit(UUID proposalId, UUID actorId) {
        Proposal proposal = getProposal(proposalId);
        var actor = resolveUser(actorId);

        if (proposal.getStatus() != ProposalStatus.DRAFT) {
            throw new InvalidStateException(
                    "Only DRAFT proposals can be submitted. Current status: " + proposal.getStatus());
        }
        if (proposal.getItems().isEmpty()) {
            throw new InvalidStateException("Cannot submit a proposal with no line items.");
        }

        BigDecimal maxDiscount = proposal.getItems().stream()
                .map(ProposalItem::getDiscountPct)
                .max(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);

        ProposalStatus newStatus;
        String action;

        if (maxDiscount.compareTo(APPROVAL_THRESHOLD) >= 0) {
            // Discount hits Finance's threshold → hold for manager approval
            newStatus = ProposalStatus.PENDING_APPROVAL;
            action = "SUBMITTED_PENDING_APPROVAL";
        } else {
            // Discount is within acceptable range → go straight out
            newStatus = ProposalStatus.SUBMITTED;
            action = "SUBMITTED";
        }

        proposal.setStatus(newStatus);
        proposal = proposalRepository.save(proposal);

        auditLogService.record(
                "PROPOSAL",
                proposalId,
                action,
                actor.getId(),
                actor.getName(),
                Map.of(
                        "status",
                        Map.of("from", ProposalStatus.DRAFT.name(), "to", newStatus.name()),
                        "maxDiscountPct",
                        maxDiscount.toPlainString()));
        return proposal;
    }

    /**
     * Approves a proposal that is pending approval, moving it to SUBMITTED.
     * This should only be called by a user with the MANAGER role.
     */
    @Transactional
    public Proposal approve(UUID proposalId, UUID actorId) {
        Proposal proposal = getProposal(proposalId);
        var actor = resolveUser(actorId);

        if (proposal.getStatus() != ProposalStatus.PENDING_APPROVAL) {
            throw new InvalidStateException(
                    "Only PENDING_APPROVAL proposals can be approved. Current: " + proposal.getStatus());
        }

        proposal.setStatus(ProposalStatus.SUBMITTED);
        proposal = proposalRepository.save(proposal);

        auditLogService.record(
                "PROPOSAL",
                proposalId,
                "APPROVED",
                actor.getId(),
                actor.getName(),
                Map.of(
                        "status",
                        Map.of(
                                "from",
                                ProposalStatus.PENDING_APPROVAL.name(),
                                "to",
                                ProposalStatus.SUBMITTED.name())));
        return proposal;
    }

    /**
     * Rejects a proposal that is pending approval.
     * A mandatory reason is recorded so the sales rep knows what to fix.
     * The sales rep can then call {@link #revise} to bring it back to DRAFT.
     */
    @Transactional
    public Proposal reject(UUID proposalId, UUID actorId, String reason) {
        Proposal proposal = getProposal(proposalId);
        var actor = resolveUser(actorId);

        if (proposal.getStatus() != ProposalStatus.PENDING_APPROVAL) {
            throw new InvalidStateException(
                    "Only PENDING_APPROVAL proposals can be rejected. Current: " + proposal.getStatus());
        }

        proposal.setStatus(ProposalStatus.REJECTED);
        proposal.setRejectionReason(reason);
        proposal = proposalRepository.save(proposal);

        auditLogService.record(
                "PROPOSAL",
                proposalId,
                "REJECTED",
                actor.getId(),
                actor.getName(),
                Map.of(
                        "status",
                        Map.of(
                                "from",
                                ProposalStatus.PENDING_APPROVAL.name(),
                                "to",
                                ProposalStatus.REJECTED.name()),
                        "reason",
                        reason));
        return proposal;
    }

    /**
     * Reverts a rejected proposal back to DRAFT so the sales rep can adjust discounts and
     * resubmit. Clears the rejection reason.
     */
    @Transactional
    public Proposal revise(UUID proposalId, UUID actorId) {
        Proposal proposal = getProposal(proposalId);
        var actor = resolveUser(actorId);

        if (proposal.getStatus() != ProposalStatus.REJECTED) {
            throw new InvalidStateException(
                    "Only REJECTED proposals can be revised. Current: " + proposal.getStatus());
        }

        proposal.setStatus(ProposalStatus.DRAFT);
        proposal.setRejectionReason(null);
        proposal = proposalRepository.save(proposal);

        auditLogService.record(
                "PROPOSAL",
                proposalId,
                "REOPENED_FOR_REVISION",
                actor.getId(),
                actor.getName(),
                Map.of(
                        "status",
                        Map.of("from", ProposalStatus.REJECTED.name(), "to", ProposalStatus.DRAFT.name())));
        return proposal;
    }

    // ── Helpers ────────────────────────────────────────────────────────────────────────────

    /** Loads a proposal and verifies it is in DRAFT (the only editable state). */
    private Proposal loadEditable(UUID proposalId) {
        Proposal proposal = getProposal(proposalId);
        if (proposal.getStatus() != ProposalStatus.DRAFT) {
            throw new InvalidStateException(
                    "Proposal cannot be edited in status: " + proposal.getStatus());
        }
        return proposal;
    }

    private User resolveUser(UUID userId) {
        return userRepository
                .findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
    }
}
