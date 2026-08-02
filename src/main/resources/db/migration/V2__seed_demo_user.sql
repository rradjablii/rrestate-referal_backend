-- Demo user matching the frontend mock's seed data.
-- Password is "password123" (BCrypt-hashed, generated with Spring Security's BCryptPasswordEncoder).
INSERT INTO users (id, full_name, email, password_hash, verified, created_at)
VALUES (
    '11111111-1111-1111-1111-111111111111',
    'Demo User',
    'demo@rrestate.test',
    '$2a$10$yRccIHrpx2PhLK68Z1SqfenhtDyytBs1f23BWYJ0x5B3IxBAlMFNq',
    TRUE,
    now()
);

INSERT INTO user_roles (user_id, role) VALUES
    ('11111111-1111-1111-1111-111111111111', 'BUYER'),
    ('11111111-1111-1111-1111-111111111111', 'SELLER'),
    ('11111111-1111-1111-1111-111111111111', 'PARTNER');
