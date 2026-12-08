INSERT INTO USERS (USERNAME, EMAIL, PASSWORD) VALUES
('santiago', 'santiago@gmail.com', '$2a$12$wBrGjX5WQZbDo6ATQ9MVSemoapBUxmdo.SDrbtDloTkWIEXp/vA1G'),
('santiago1', 'santiago1@gmail.com', '$2a$12$V3NCU3JfvTy6AruhuMpDCOB2melwIn12A/Jgdwm2wX0053YUegJJu'),
('santiago2', 'santiago2@gmail.com', '$2a$12$N2cxMIOjaGZVPrPtRXQzMOM4aNl7sS4QeGf7odf68UdZyoOsQUEw6'),
('santiago3', 'santiago3@gmail.com', '$2a$12$b6aJYgbXLEF0qxeXSSRGDeRm9QrRgNx2QN8gLX/BKmH9BNIotKn/i'),
('santiago4', 'santiago4@gmail.com', '$2a$12$9nDH38K9PsvJt4o0P.ui2..hXx2zaBzfh/xnVbxd3WBMWIiNGUhmu');

INSERT INTO Categories (category_name) VALUES
    ('Mens T-Shirts'),
    ('Smartphones'),
    ('Apparel'),
    ('Home Appliances'),
    ('Toys'),
    ('Furniture'),
    ('Books'),
    ('Sports Equipment'),
    ('Beauty Products'),
    ('Automotive'),
    ('Outdoor Gear'),
    ('Electronics'),
    ('Kitchen Appliances'),
    ('Baby Products'),
    ('Health & Fitness'),
    ('Garden & Outdoor'),
    ('Pet Supplies'),
    ('Office Supplies'),
    ('Jewelry & Watches'),
    ('Travel & Luggage'),
    ('Musical Instruments'),
    ('Crafts & Hobbies'),
    ('Collectibles & Memorabilia'),
    ('Art & Decor'),
    ('Food & Beverages'),
    ('Stationery & Gift Wrapping'),
    ('Electrical & Lighting'),
    ('DIY & Tools'),
    ('Party Supplies'),
    ('Educational Toys');

INSERT INTO roles (role_name) VALUES
    ('ROLE_USER'),
    ('ROLE_ADMIN'),
    ('ROLE_SELLER');

INSERT INTO user_roles (user_id, role_id)
SELECT u.user_id, r.role_id
FROM users u
CROSS JOIN roles r
WHERE r.role_name IN ('ROLE_USER', 'ROLE_SELLER')
   OR (u.username = 'santiago' AND r.role_name = 'ROLE_ADMIN');

INSERT INTO addresses (street, building_name, city, state, country, zip_code) VALUES
    ('123 Main Street', 'santiago Residence', 'Austin', 'Texas', 'United States', '78701'),
    ('45 Market Road', 'santiago1 Residence', 'Seattle', 'Washington', 'United States', '98101'),
    ('78 Oak Avenue', 'santiago2 Residence', 'Denver', 'Colorado', 'United States', '80202'),
    ('210 Lake Drive', 'santiago3 Residence', 'Chicago', 'Illinois', 'United States', '60601'),
    ('9 Garden Lane', 'santiago4 Residence', 'Boston', 'Massachusetts', 'United States', '02108');

INSERT INTO user_addresses (user_id, address_id)
SELECT u.user_id, a.address_id
FROM users u
JOIN addresses a ON a.building_name = u.username || ' Residence';

INSERT INTO PRODUCTS (PRODUCT_NAME, DESCRIPTION, IMAGE, QUANTITY, PRICE, DISCOUNT, SPECIAL_PRICE, CATEGORY_ID, SELLER_ID) VALUES
    ('Classic Cotton T-Shirt', 'Soft cotton crew-neck T-shirt for everyday wear.', 'Classic Cotton T-Shirt.png', 120, 120.00, 30.00, 84.00, 1, 1),
    ('Nova X Smartphone', 'Unlocked smartphone with a 6.5-inch display and 128 GB storage.', 'Nova X Smartphone.png', 35, 500.00, 8, 460.00, 2, 2),
    ('Everyday Cooking', 'A practical cookbook with recipes for home cooks.', 'Everyday Cooking.png', 48, 30.00, 15, 25.50, 7, 3),
    ('Wireless Bluetooth Headphones', 'Over-ear headphones with wireless connectivity and padded ear cups.', 'Wireless Bluetooth Headphones.png', 60, 90.00, 12, 79.20, 12, 4),
    ('Compact Air Fryer', 'Countertop air fryer with adjustable temperature and timer controls.', 'Compact Air Fryer.png', 25, 120.00, 10, 108.00, 13, 5),
    ('Ergonomic Office Chair', 'Adjustable office chair with lumbar support and a breathable back.', 'Ergonomic Office Chair.png', 18, 200.00, 5, 190.00, 6, 1),
    ('Adjustable Dumbbell Set', 'Compact adjustable dumbbells for strength training at home.', 'Adjustable Dumbbell Set.png', 22, 150.00, 10, 135.00, 8, 2),
    ('Daily Moisturizer', 'Lightweight daily face moisturizer for normal and dry skin.', 'Daily Moisturizer.png', 75, 20.00, 5, 19.00, 9, 3),
    ('Building Block Set', 'Creative building block set for ages 6 and up.', 'Building Block Set.png', 40, 40.00, 10, 36.00, 5, 4),
    ('Carry-On Travel Luggage', 'Lightweight carry-on suitcase with spinner wheels and a telescoping handle.', 'Carry-On Travel Luggage.png', 16, 130.00, 15, 110.50, 20, 5);
