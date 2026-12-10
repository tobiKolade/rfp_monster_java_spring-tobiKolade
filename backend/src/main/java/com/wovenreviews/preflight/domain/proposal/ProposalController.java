package com.wovenreviews.preflight.domain.proposal;

import com.wovenreviews.preflight.domain.proposal.dto.AddProposalItemRequest;
import com.wovenreviews.preflight.domain.proposal.dto.CreateProposalRequest;
import com.wovenreviews.preflight.domain.proposal.dto.ProposalResponse;
import com.wovenreviews.preflight.domain.proposal.dto.RejectProposalRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/proposals")
class ProposalController {

    private final ProposalService proposalService;

    ProposalController(ProposalService proposalService) {
        this.proposalService = proposalService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ProposalResponse create(@Valid @RequestBody CreateProposalRequest request) {
        return ProposalResponse.from(proposalService.createProposal(request));
    }

    @GetMapping("/{id}")
    ProposalResponse get(@PathVariable UUID id) {
        return ProposalResponse.from(proposalService.getProposal(id));
    }

    @GetMapping
    List<ProposalResponse> listByRfp(@RequestParam UUID rfpId) {
        return proposalService.listByRfp(rfpId).stream()
                .map(ProposalResponse::from)
                .toList();
    }

    @PostMapping("/{id}/items")
    @ResponseStatus(HttpStatus.CREATED)
    ProposalResponse addItem(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID actorId,
            @Valid @RequestBody AddProposalItemRequest request) {
        return ProposalResponse.from(proposalService.addItem(id, actorId, request));
    }

    @DeleteMapping("/{id}/items/{itemId}")
    ProposalResponse removeItem(
            @PathVariable UUID id,
            @PathVariable UUID itemId,
            @RequestHeader("X-User-Id") UUID actorId) {
        return ProposalResponse.from(proposalService.removeItem(id, itemId, actorId));
    }

    /**
     * Submits the proposal.
     *
     * <p>Inspect the returned {@code status} field to know which path was taken:
     * <ul>
     *   <li>{@code SUBMITTED} — all discounts were below 20%; gone straight to the customer.
     *   <li>{@code PENDING_APPROVAL} — at least one line item discounts ≥ 20%; a manager must
     *       approve before the proposal reaches the customer.
     * </ul>
     */
    @PostMapping("/{id}/submit")
    ProposalResponse submit(
            @PathVariable UUID id, @RequestHeader("X-User-Id") UUID actorId) {
        return ProposalResponse.from(proposalService.submit(id, actorId));
    }

    /** Approves a pending proposal and moves it to SUBMITTED. Manager action. */
    @PostMapping("/{id}/approve")
    ProposalResponse approve(
            @PathVariable UUID id, @RequestHeader("X-User-Id") UUID actorId) {
        return ProposalResponse.from(proposalService.approve(id, actorId));
    }

    /** Rejects a pending proposal with a mandatory reason. Manager action. */
    @PostMapping("/{id}/reject")
    ProposalResponse reject(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID actorId,
            @Valid @RequestBody RejectProposalRequest request) {
        return ProposalResponse.from(proposalService.reject(id, actorId, request.reason()));
    }

    /** Reverts a rejected proposal to DRAFT so the sales rep can adjust discounts and resubmit. */
    @PostMapping("/{id}/revise")
    ProposalResponse revise(
            @PathVariable UUID id, @RequestHeader("X-User-Id") UUID actorId) {
        return ProposalResponse.from(proposalService.revise(id, actorId));
    }
}
