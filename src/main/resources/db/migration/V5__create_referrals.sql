CREATE TABLE referrals (
    id                 UUID PRIMARY KEY,
    listing_id         UUID NOT NULL REFERENCES listings(id) ON DELETE CASCADE,
    listing_title      VARCHAR(255) NOT NULL,
    listing_price      NUMERIC(14, 2) NOT NULL,
    commission_percent NUMERIC(5, 2) NOT NULL,
    commission_amount  NUMERIC(14, 2),
    seller_id          UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    partner_id         UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    status             VARCHAR(20) NOT NULL,
    buyer_name         VARCHAR(255),
    buyer_email        VARCHAR(255),
    buyer_phone        VARCHAR(50),
    created_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_referrals_listing_id ON referrals (listing_id);
CREATE INDEX idx_referrals_partner_id ON referrals (partner_id);
CREATE INDEX idx_referrals_seller_id ON referrals (seller_id);
