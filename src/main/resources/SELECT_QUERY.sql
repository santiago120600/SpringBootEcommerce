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

-- Products in each cart
SELECT u.user_id, u.username, c.cart_id, ci.cart_item_id,
       p.product_id, p.product_name, ci.quantity,
       ci.product_price, ci.discount
FROM carts c
JOIN users u ON u.user_id = c.user_id
LEFT JOIN cart_items ci ON ci.cart_id = c.cart_id
LEFT JOIN products p ON p.product_id = ci.product_id
ORDER BY u.user_id, c.cart_id, ci.cart_item_id;

-- Products in each order
SELECT u.user_id, u.username, o.order_id, oi.order_item_id,
       p.product_id, p.product_name, oi.quantity,
       oi.ordered_product_price, oi.discount
FROM orders o
JOIN users u ON u.user_id = o.user_id
LEFT JOIN order_items oi ON oi.order_id = o.order_id
LEFT JOIN products p ON p.product_id = oi.product_id
ORDER BY o.order_id, oi.order_item_id;

-- Orders with their payment
SELECT o.order_id, o.order_date, o.order_status, o.total_amount,
       p.payment_id, p.payment_method
FROM orders o
LEFT JOIN payments p ON p.payment_id = o.payment_id
ORDER BY o.order_id;

-- Carts with their users
SELECT c.cart_id, c.total_price,
       u.user_id, u.username, u.email
FROM carts c
JOIN users u ON u.user_id = c.user_id
ORDER BY c.cart_id;

-- Orders with their users
SELECT o.order_id, o.order_date, o.order_status, o.total_amount,
       u.user_id, u.username, u.email
FROM orders o
JOIN users u ON u.user_id = o.user_id
ORDER BY o.order_id;
