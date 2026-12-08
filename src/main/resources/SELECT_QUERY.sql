-- Users and their roles
SELECT u.user_id, u.username, u.email, r.role_id, r.role_name
FROM users u
LEFT JOIN user_roles ur ON ur.user_id = u.user_id
LEFT JOIN roles r ON r.role_id = ur.role_id;

SELECT
    u.user_id,
    u.username,
    u.email,
    GROUP_CONCAT(r.role_name ORDER BY r.role_name SEPARATOR ', ') AS roles
FROM users u
LEFT JOIN user_roles ur ON ur.user_id = u.user_id
LEFT JOIN roles r ON r.role_id = ur.role_id
GROUP BY
    u.user_id,
    u.username,
    u.email;

-- Users and their addresses
SELECT u.user_id, u.username, a.address_id, a.street, a.building_name,
       a.city, a.state, a.country, a.zip_code
FROM users u
LEFT JOIN user_addresses ua ON ua.user_id = u.user_id
LEFT JOIN addresses a ON a.address_id = ua.address_id;

-- Products and their categories
SELECT p.product_id, p.product_name, c.category_id, c.category_name
FROM products p
LEFT JOIN categories c ON c.category_id = p.category_id;

-- Products and their seller
SELECT p.product_id, p.product_name, u.user_id AS seller_id,
       u.username AS seller_username, u.email AS seller_email
FROM products p
LEFT JOIN users u ON u.user_id = p.seller_id;
