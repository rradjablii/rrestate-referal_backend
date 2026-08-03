package com.rradjabli.rrestatereferal_backend.earnings;

import com.rradjabli.rrestatereferal_backend.referral.Referral;
import com.rradjabli.rrestatereferal_backend.referral.ReferralRepository;
import com.rradjabli.rrestatereferal_backend.referral.ReferralStatus;
import com.rradjabli.rrestatereferal_backend.user.Role;
import com.rradjabli.rrestatereferal_backend.user.User;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;

@Service
public class EarningsService {

    private final ReferralRepository referralRepository;

    public EarningsService(ReferralRepository referralRepository) {
        this.referralRepository = referralRepository;
    }

    public EarningsSummaryResponse summary(User caller) {
        PartnerEarnings partner = caller.getRoles().contains(Role.PARTNER) ? partnerEarnings(caller) : null;
        SellerEarnings seller = caller.getRoles().contains(Role.SELLER) ? sellerEarnings(caller) : null;
        return new EarningsSummaryResponse(partner, seller);
    }

    private PartnerEarnings partnerEarnings(User caller) {
        long activeCount = referralRepository.findByPartnerIdAndStatus(caller.getId(), ReferralStatus.ACTIVE).size();
        List<Referral> pending = referralRepository.findByPartnerIdAndStatus(caller.getId(), ReferralStatus.BUYER_SUBMITTED);
        BigDecimal pendingValue = pending.stream()
                .map(r -> r.getListingPrice().multiply(r.getCommissionPercent()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalEarned = referralRepository.findByPartnerIdAndStatus(caller.getId(), ReferralStatus.SALE_CONFIRMED).stream()
                .map(Referral::getCommissionAmount)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PartnerEarnings(activeCount, pending.size(), pendingValue, totalEarned);
    }

    private SellerEarnings sellerEarnings(User caller) {
        long activeReferralsCount = referralRepository.findBySellerIdAndStatusIn(caller.getId(),
                Set.of(ReferralStatus.ACTIVE, ReferralStatus.BUYER_SUBMITTED)).size();
        long pendingConfirmationCount = referralRepository.findBySellerIdAndStatus(caller.getId(), ReferralStatus.BUYER_SUBMITTED).size();
        BigDecimal totalPaidOut = referralRepository.findBySellerIdAndStatus(caller.getId(), ReferralStatus.SALE_CONFIRMED).stream()
                .map(Referral::getCommissionAmount)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new SellerEarnings(activeReferralsCount, pendingConfirmationCount, totalPaidOut);
    }
}
