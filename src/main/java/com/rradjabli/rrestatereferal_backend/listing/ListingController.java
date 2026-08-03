package com.rradjabli.rrestatereferal_backend.listing;

import com.rradjabli.rrestatereferal_backend.common.dto.PagedResponse;
import com.rradjabli.rrestatereferal_backend.user.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SELLER')")
    public ListingResponse create(@AuthenticationPrincipal UserPrincipal principal,
                                   @Valid @RequestBody CreateListingRequest request) {
        return new ListingResponse(listingService.create(principal.getUser(), request));
    }

    @GetMapping
    public PagedResponse<ListingDto> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) PropertyType propertyType,
            @RequestParam(required = false) BigDecimal minCommission,
            @RequestParam(required = false) UUID sellerId,
            @RequestParam(required = false) ListingStatus status) {
        return listingService.list(page, pageSize, search, propertyType, minCommission, sellerId, status);
    }

    @GetMapping("/{id}")
    public ListingResponse get(@PathVariable UUID id) {
        return new ListingResponse(listingService.get(id));
    }

    @PatchMapping("/{id}")
    public ListingResponse update(@AuthenticationPrincipal UserPrincipal principal,
                                   @PathVariable UUID id,
                                   @Valid @RequestBody UpdateListingRequest request) {
        return new ListingResponse(listingService.update(principal.getUser(), id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        listingService.delete(principal.getUser(), id);
    }
}
