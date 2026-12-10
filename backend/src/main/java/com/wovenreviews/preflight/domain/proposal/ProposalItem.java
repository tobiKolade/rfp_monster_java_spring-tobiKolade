package com.wovenreviews.preflight.domain.proposal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "proposal_items")
@Getter
@Setter
@NoArgsConstructor
public class ProposalItem {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proposal_id", nullable = false)
    private Proposal proposal;

    @Column(name = "description", nullable = false, length = 500)
    private String description;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    /**
     * Discount as a decimal fraction — 0.0000 = 0%, 0.2000 = 20%, 1.0000 = 100%.
     * Finance's threshold for the approval gate: any value >= 0.2000.
     */
    @Column(name = "discount_pct", nullable = false, precision = 5, scale = 4)
    private BigDecimal discountPct;

    @PrePersist
    protected void prePersist() {
        if (id == null) id = UUID.randomUUID();
        if (discountPct == null) discountPct = BigDecimal.ZERO;
        if (quantity == 0) quantity = 1;
    }
}
