package com.wovenreviews.preflight.domain.proposal;

public enum ProposalStatus {

    /** Being assembled by the sales rep — items can be added/removed freely. */
    DRAFT,

    /**
     * Submitted with a discount ≥ 20%; awaiting manager approval before it can go to the
     * customer.  Finance's threshold: margin is at risk above this level.
     */
    PENDING_APPROVAL,

    /** Manager approved the discount; proposal forwarded to the customer. */
    APPROVED,

    /** Manager rejected the discount; sales rep must revise before resubmitting. */
    REJECTED,

    /** Sent to the customer — either directly (no large discount) or after approval. */
    SUBMITTED
}
