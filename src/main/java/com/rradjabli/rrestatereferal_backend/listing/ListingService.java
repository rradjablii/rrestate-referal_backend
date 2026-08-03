package com.rradjabli.rrestatereferal_backend.listing;

import com.rradjabli.rrestatereferal_backend.common.dto.PagedResponse;
import com.rradjabli.rrestatereferal_backend.common.exception.ForbiddenException;
import com.rradjabli.rrestatereferal_backend.common.exception.NotFoundException;
import com.rradjabli.rrestatereferal_backend.user.User;
import com.rradjabli.rrestatereferal_backend.user.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class ListingService {

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;

    public ListingService(ListingRepository listingRepository, UserRepository userRepository) {
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ListingDto create(User seller, CreateListingRequest request) {
        Listing listing = Listing.builder()
                .id(UUID.randomUUID())
                .sellerId(seller.getId())
                .title(request.title())
                .description(request.description())
                .propertyType(request.propertyType())
                .status(ListingStatus.ACTIVE)
                .price(request.price())
                .commissionPercent(request.commissionPercent())
                .address(request.address().toAddress())
                .bedrooms(request.bedrooms())
                .bathrooms(request.bathrooms())
                .areaSqft(request.areaSqft())
                .imageUrls(request.imageUrls() != null ? request.imageUrls() : new java.util.ArrayList<>())
                .build();
        listingRepository.saveAndFlush(listing);
        return toDto(listing, seller);
    }

    public PagedResponse<ListingDto> list(int page, int pageSize, String search, PropertyType propertyType,
                                           BigDecimal minCommission, UUID sellerId, ListingStatus status) {
        Specification<Listing> spec = Specification.unrestricted();
        if (search != null && !search.isBlank()) {
            spec = spec.and(ListingSpecifications.search(search));
        }
        if (propertyType != null) {
            spec = spec.and(ListingSpecifications.propertyType(propertyType));
        }
        if (minCommission != null) {
            spec = spec.and(ListingSpecifications.minCommission(minCommission));
        }
        if (sellerId != null) {
            spec = spec.and(ListingSpecifications.sellerId(sellerId));
        }
        if (status != null) {
            spec = spec.and(ListingSpecifications.status(status));
        }
        // Public browse (no sellerId filter) excludes archived listings; "my listings" (sellerId given) sees everything.
        if (sellerId == null) {
            spec = spec.and(ListingSpecifications.statusNot(ListingStatus.ARCHIVED));
        }

        var listingsPage = listingRepository.findAll(spec, PageRequest.of(page, pageSize));
        var sellerNames = userRepository.findAllById(
                        listingsPage.getContent().stream().map(Listing::getSellerId).distinct().toList())
                .stream()
                .collect(java.util.stream.Collectors.toMap(User::getId, User::getFullName));

        var pageResult = listingsPage.map(listing ->
                ListingDto.from(listing, sellerNames.getOrDefault(listing.getSellerId(), "Unknown")));
        return PagedResponse.from(pageResult);
    }

    public ListingDto get(UUID id) {
        Listing listing = findOrThrow(id);
        return toDto(listing, null);
    }

    @Transactional
    public ListingDto update(User caller, UUID id, UpdateListingRequest request) {
        Listing listing = findOrThrow(id);
        requireOwner(caller, listing);

        if (request.title() != null) listing.setTitle(request.title());
        if (request.description() != null) listing.setDescription(request.description());
        if (request.propertyType() != null) listing.setPropertyType(request.propertyType());
        if (request.price() != null) listing.setPrice(request.price());
        if (request.commissionPercent() != null) listing.setCommissionPercent(request.commissionPercent());
        if (request.address() != null) listing.setAddress(request.address().toAddress());
        if (request.bedrooms() != null) listing.setBedrooms(request.bedrooms());
        if (request.bathrooms() != null) listing.setBathrooms(request.bathrooms());
        if (request.areaSqft() != null) listing.setAreaSqft(request.areaSqft());
        if (request.imageUrls() != null) listing.setImageUrls(request.imageUrls());
        if (request.status() != null) listing.setStatus(request.status());

        listingRepository.save(listing);
        return toDto(listing, caller);
    }

    @Transactional
    public void delete(User caller, UUID id) {
        Listing listing = findOrThrow(id);
        requireOwner(caller, listing);
        listingRepository.delete(listing);
    }

    private Listing findOrThrow(UUID id) {
        return listingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Listing not found"));
    }

    private void requireOwner(User caller, Listing listing) {
        if (!listing.getSellerId().equals(caller.getId())) {
            throw new ForbiddenException("You do not own this listing");
        }
    }

    private ListingDto toDto(Listing listing, User knownSeller) {
        String sellerName = knownSeller != null && knownSeller.getId().equals(listing.getSellerId())
                ? knownSeller.getFullName()
                : userRepository.findById(listing.getSellerId()).map(User::getFullName).orElse("Unknown");
        return ListingDto.from(listing, sellerName);
    }
}
