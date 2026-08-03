package com.rradjabli.rrestatereferal_backend.listing;

import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.UUID;

class ListingSpecifications {

    private ListingSpecifications() {
    }

    static Specification<Listing> search(String search) {
        return (root, query, cb) -> {
            String pattern = "%" + search.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("address").get("city")), pattern),
                    cb.like(cb.lower(root.get("address").get("state")), pattern)
            );
        };
    }

    static Specification<Listing> propertyType(PropertyType propertyType) {
        return (root, query, cb) -> cb.equal(root.get("propertyType"), propertyType);
    }

    static Specification<Listing> minCommission(BigDecimal minCommission) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("commissionPercent"), minCommission);
    }

    static Specification<Listing> sellerId(UUID sellerId) {
        return (root, query, cb) -> cb.equal(root.get("sellerId"), sellerId);
    }

    static Specification<Listing> status(ListingStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    static Specification<Listing> statusNot(ListingStatus status) {
        return (root, query, cb) -> cb.notEqual(root.get("status"), status);
    }
}
