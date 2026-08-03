package com.rradjabli.rrestatereferal_backend.referral;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface ReferralRepository extends JpaRepository<Referral, UUID>, JpaSpecificationExecutor<Referral> {

    boolean existsByListingIdAndPartnerIdAndStatusIn(UUID listingId, UUID partnerId, Collection<ReferralStatus> statuses);

    List<Referral> findByPartnerIdAndStatus(UUID partnerId, ReferralStatus status);

    List<Referral> findByPartnerIdAndStatusIn(UUID partnerId, Collection<ReferralStatus> statuses);

    List<Referral> findBySellerIdAndStatus(UUID sellerId, ReferralStatus status);

    List<Referral> findBySellerIdAndStatusIn(UUID sellerId, Collection<ReferralStatus> statuses);
}
