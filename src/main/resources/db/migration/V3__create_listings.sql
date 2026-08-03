CREATE TABLE listings (
    id                  UUID PRIMARY KEY,
    seller_id           UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title               VARCHAR(255) NOT NULL,
    description         TEXT NOT NULL,
    property_type       VARCHAR(20) NOT NULL,
    status              VARCHAR(20) NOT NULL,
    price               NUMERIC(14, 2) NOT NULL,
    commission_percent  NUMERIC(5, 2) NOT NULL,
    address_line1       VARCHAR(255) NOT NULL,
    address_city        VARCHAR(255) NOT NULL,
    address_state       VARCHAR(255) NOT NULL,
    address_zip_code    VARCHAR(20) NOT NULL,
    address_country     VARCHAR(255) NOT NULL,
    bedrooms            INTEGER,
    bathrooms           DOUBLE PRECISION,
    area_sqft           INTEGER,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_listings_seller_id ON listings (seller_id);
CREATE INDEX idx_listings_status ON listings (status);

CREATE TABLE listing_images (
    listing_id UUID NOT NULL REFERENCES listings(id) ON DELETE CASCADE,
    position   INTEGER NOT NULL,
    url        TEXT NOT NULL,
    PRIMARY KEY (listing_id, position)
);
