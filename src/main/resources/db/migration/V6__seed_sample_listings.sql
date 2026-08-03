-- Sample listings owned by the demo user, matching the frontend mock's seed data shape.
INSERT INTO listings (
    id, seller_id, title, description, property_type, status, price, commission_percent,
    address_line1, address_city, address_state, address_zip_code, address_country,
    bedrooms, bathrooms, area_sqft, created_at, updated_at
) VALUES
    (
        '22222222-2222-2222-2222-222222222221',
        '11111111-1111-1111-1111-111111111111',
        'Sunny 3BR House in Maple Grove',
        'A bright, updated 3-bedroom house with a large backyard and a two-car garage.',
        'HOUSE', 'ACTIVE', 450000.00, 2.5,
        '142 Maple St', 'Springfield', 'IL', '62701', 'USA',
        3, 2.0, 1850, now(), now()
    ),
    (
        '22222222-2222-2222-2222-222222222222',
        '11111111-1111-1111-1111-111111111111',
        'Modern Downtown Condo',
        'Sleek 2-bedroom condo with skyline views, steps from restaurants and transit.',
        'CONDO', 'ACTIVE', 320000.00, 3.0,
        '900 Lakeshore Dr', 'Chicago', 'IL', '60601', 'USA',
        2, 2.0, 1100, now(), now()
    ),
    (
        '22222222-2222-2222-2222-222222222223',
        '11111111-1111-1111-1111-111111111111',
        'Cozy Apartment Near Campus',
        'Great starter or rental-income apartment near the university.',
        'APARTMENT', 'PENDING', 185000.00, 2.0,
        '58 College Ave', 'Champaign', 'IL', '61820', 'USA',
        1, 1.0, 700, now(), now()
    ),
    (
        '22222222-2222-2222-2222-222222222224',
        '11111111-1111-1111-1111-111111111111',
        'Vacant Lot Ready to Build',
        'Half-acre lot in a growing suburb, utilities already at the street.',
        'LAND', 'ACTIVE', 95000.00, 5.0,
        '0 County Road 12', 'Bloomington', 'IL', '61701', 'USA',
        NULL, NULL, NULL, now(), now()
    );
