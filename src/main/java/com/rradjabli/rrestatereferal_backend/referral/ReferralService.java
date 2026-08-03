package com.rradjabli.rrestatereferal_backend.referral;

import com.rradjabli.rrestatereferal_backend.common.dto.PagedResponse;
import com.rradjabli.rrestatereferal_backend.common.exception.ConflictException;
import com.rradjabli.rrestatereferal_backend.common.exception.ForbiddenException;
import com.rradjabli.rrestatereferal_backend.common.exception.NotFoundException;
import com.rradjabli.rrestatereferal_backend.common.exception.ValidationException;
import com.rradjabli.rrestatereferal_backend.listing.Listing;
import com.rradjabli.rrestatereferal_backend.listing.ListingRepository;
import com.rradjabli.rrestatereferal_backend.listing.ListingStatus;
import com.rradjabli.rrestatereferal_backend.notification.NotificationService;
import com.rradjabli.rrestatereferal_backend.notification.NotificationType;
import com.rradjabli.rrestatereferal_backend.user.Role;
import com.rradjabli.rrestatereferal_backend.user.User;
import com.rradjabli.rrestatereferal_backend.user.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class ReferralService {

    private static final Set<ReferralStatus> OPEN_PARTNER_STATUSES = Set.of(ReferralStatus.ACTIVE, ReferralStatus.BUYER_SUBMITTED);

    private final ReferralRepository referralRepository;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ReferralService(ReferralRepository referralRepository, ListingRepository listingRepository,
                            UserRepository userRepository, NotificationService notificationService) {
        this.referralRepository = referralRepository;
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public ReferralDto create(User partner, CreateReferralRequest request) {
        if (!partner.getRoles().contains(Role.PARTNER) || !partner.isVerified()) {
            throw new ForbiddenException("Only verified partners can promote listings");
        }

        Listing listing = listingRepository.findById(request.listingId())
                .orElseThrow(() -> new NotFoundException("LISTING_NOT_FOUND", "Listing not found"));

        if (listing.getSellerId().equals(partner.getId())) {
            throw new ForbiddenException("You cannot promote your own listing");
        }

        if (referralRepository.existsByListingIdAndPartnerIdAndStatusIn(listing.getId(), partner.getId(), OPEN_PARTNER_STATUSES)) {
            throw new ConflictException("ALREADY_PROMOTING", "You are already promoting this listing");
        }

        Referral referral = Referral.builder()
                .id(UUID.randomUUID())
                .listingId(listing.getId())
                .listingTitle(listing.getTitle())
                .listingPrice(listing.getPrice())
                .commissionPercent(listing.getCommissionPercent())
                .sellerId(listing.getSellerId())
                .partnerId(partner.getId())
                .status(ReferralStatus.ACTIVE)
                .build();
        referralRepository.saveAndFlush(referral);

        return toDto(referral, Map.of(partner.getId(), partner.getFullName()));
    }

    public PagedResponse<ReferralDto> list(User caller, String view, ReferralStatus status, int page, int pageSize) {
        boolean incoming = "incoming".equalsIgnoreCase(view);
        if (view != null && !view.isBlank() && !"mine".equalsIgnoreCase(view) && !incoming) {
            throw new ValidationException("Validation failed", Map.of("view", List.of("Must be 'mine' or 'incoming'")));
        }

        Specification<Referral> spec = incoming
                ? (root, query, cb) -> cb.equal(root.get("sellerId"), caller.getId())
                : (root, query, cb) -> cb.equal(root.get("partnerId"), caller.getId());
        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }

        var referralsPage = referralRepository.findAll(spec, PageRequest.of(page, pageSize));
        Map<UUID, String> names = resolveNames(referralsPage.getContent());
        var dtoPage = referralsPage.map(referral -> toDto(referral, names));
        return PagedResponse.from(dtoPage);
    }

    @Transactional
    public ReferralDto submitBuyer(User partner, UUID referralId, SubmitBuyerRequest request) {
        Referral referral = findOrThrow(referralId);
        if (!referral.getPartnerId().equals(partner.getId())) {
            throw new ForbiddenException("You are not the partner on this referral");
        }
        if (referral.getStatus() != ReferralStatus.ACTIVE) {
            throw new ConflictException("INVALID_STATUS", "Referral must be ACTIVE to submit a buyer");
        }

        referral.setBuyerName(request.buyerName());
        referral.setBuyerEmail(request.buyerEmail());
        referral.setBuyerPhone(request.buyerPhone());
        referral.setStatus(ReferralStatus.BUYER_SUBMITTED);
        referralRepository.save(referral);

        notificationService.create(referral.getSellerId(), NotificationType.BUYER_SUBMITTED,
                "%s submitted a buyer for \"%s\".".formatted(partner.getFullName(), referral.getListingTitle()),
                "/referrals/incoming");

        return toDto(referral, Map.of(partner.getId(), partner.getFullName()));
    }

    @Transactional
    public ReferralDto updateStatus(User seller, UUID referralId, UpdateReferralStatusRequest request) {
        Referral referral = findOrThrow(referralId);
        if (!referral.getSellerId().equals(seller.getId())) {
            throw new ForbiddenException("You are not the seller on this referral");
        }
        if (referral.getStatus() != ReferralStatus.BUYER_SUBMITTED) {
            throw new ConflictException("INVALID_STATUS", "Referral must be BUYER_SUBMITTED to confirm or decline");
        }
        if (request.status() != ReferralStatus.SALE_CONFIRMED && request.status() != ReferralStatus.DECLINED) {
            throw new ConflictException("INVALID_STATUS", "Status must be SALE_CONFIRMED or DECLINED");
        }

        if (request.status() == ReferralStatus.SALE_CONFIRMED) {
            referral.setCommissionAmount(referral.getListingPrice()
                    .multiply(referral.getCommissionPercent())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
            referral.setStatus(ReferralStatus.SALE_CONFIRMED);

            Listing listing = listingRepository.findById(referral.getListingId())
                    .orElseThrow(() -> new NotFoundException("Listing not found"));
            listing.setStatus(ListingStatus.SOLD);
            listingRepository.save(listing);

            notificationService.create(referral.getPartnerId(), NotificationType.SALE_CONFIRMED,
                    "Your referral for \"%s\" was confirmed as a sale.".formatted(referral.getListingTitle()),
                    "/referrals/mine");
        } else {
            referral.setStatus(ReferralStatus.DECLINED);
            notificationService.create(referral.getPartnerId(), NotificationType.REFERRAL_DECLINED,
                    "Your referral for \"%s\" was declined.".formatted(referral.getListingTitle()),
                    "/referrals/mine");
        }

        referralRepository.save(referral);
        return toDto(referral, Map.of(seller.getId(), seller.getFullName()));
    }

    @Transactional
    public void delete(User partner, UUID referralId) {
        Referral referral = findOrThrow(referralId);
        if (!referral.getPartnerId().equals(partner.getId())) {
            throw new ForbiddenException("You are not the partner on this referral");
        }
        if (referral.getStatus() != ReferralStatus.ACTIVE) {
            throw new ConflictException("INVALID_STATUS", "Referral must be ACTIVE to cancel");
        }
        referral.setStatus(ReferralStatus.CANCELLED);
        referralRepository.save(referral);
    }

    private Referral findOrThrow(UUID id) {
        return referralRepository.findById(id).orElseThrow(() -> new NotFoundException("Referral not found"));
    }

    private Map<UUID, String> resolveNames(List<Referral> referrals) {
        Set<UUID> ids = new java.util.HashSet<>();
        referrals.forEach(r -> {
            ids.add(r.getSellerId());
            ids.add(r.getPartnerId());
        });
        return userRepository.findAllById(ids).stream()
                .collect(java.util.stream.Collectors.toMap(User::getId, User::getFullName));
    }

    private ReferralDto toDto(Referral referral, Map<UUID, String> knownNames) {
        Map<UUID, String> names = new java.util.HashMap<>(knownNames);
        for (UUID id : List.of(referral.getSellerId(), referral.getPartnerId())) {
            names.computeIfAbsent(id, k -> userRepository.findById(k).map(User::getFullName).orElse("Unknown"));
        }
        return ReferralDto.from(referral, names.get(referral.getSellerId()), names.get(referral.getPartnerId()));
    }
}
