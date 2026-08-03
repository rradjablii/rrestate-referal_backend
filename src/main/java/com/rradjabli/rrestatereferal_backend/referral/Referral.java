package com.rradjabli.rrestatereferal_backend.referral;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.domain.Persistable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "referrals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Referral implements Persistable<UUID> {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID listingId;

    // Snapshots taken at creation time - the spec treats these as immutable on the
    // referral even if the underlying listing is edited afterwards.
    @Column(nullable = false)
    private String listingTitle;

    @Column(nullable = false)
    private BigDecimal listingPrice;

    @Column(nullable = false)
    private BigDecimal commissionPercent;

    private BigDecimal commissionAmount;

    @Column(nullable = false)
    private UUID sellerId;

    @Column(nullable = false)
    private UUID partnerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReferralStatus status;

    private String buyerName;

    private String buyerEmail;

    private String buyerPhone;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    @Transient
    @Builder.Default
    private boolean isNew = true;

    @Override
    public boolean isNew() {
        return isNew;
    }

    @PostLoad
    @PostPersist
    void markNotNew() {
        this.isNew = false;
    }
}
