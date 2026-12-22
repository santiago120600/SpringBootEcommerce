# Entity Relationship Diagram

Derived from the JPA entities in `src/main/java/com/ecommerce/springecom/model`.

```mermaid
erDiagram
    USERS |o--o{ PRODUCTS : "sells (seller_id)"
    USERS ||--o| CARTS : "owns (user_id)"
    USERS |o--o{ ORDERS : "places (user_id)"
    USERS }o--o{ ROLES : "user_roles"
    USERS }o--o{ ADDRESSES : "user_addresses"

    CATEGORIES |o--o{ PRODUCTS : "category_id"

    CARTS ||--o{ CART_ITEMS : "cart_id"
    PRODUCTS |o--o{ CART_ITEMS : "product_id"

    ORDERS ||--o{ ORDER_ITEMS : "order_id"
    PRODUCTS |o--o{ ORDER_ITEMS : "product_id"
    ORDERS |o--o| PAYMENTS : "payment_id"

    USERS {
        bigint user_id PK
        varchar username UK
        varchar email UK
        varchar password
    }

    ROLES {
        bigint role_id PK
        varchar role_name "ROLE_USER|ROLE_ADMIN|ROLE_SELLER"
    }

    USER_ROLES {
        bigint user_id FK
        bigint role_id FK
    }

    ADDRESSES {
        bigint address_id PK
        varchar street
        varchar building_name
        varchar city
        varchar state
        varchar country
        varchar zip_code
    }

    USER_ADDRESSES {
        bigint user_id FK
        bigint address_id FK
    }

    PRODUCTS {
        bigint product_id PK
        varchar product_name
        varchar description
        varchar image
        int quantity
        double price
        double discount
        double special_price
        bigint category_id FK
        bigint seller_id FK
    }

    CATEGORIES {
        bigint category_id PK
        varchar category_name UK
    }

    CARTS {
        bigint cart_id PK
        double total_price
        bigint user_id FK,UK
    }

    CART_ITEMS {
        bigint cart_item_id PK
        double discount
        double product_price
        int quantity
        bigint cart_id FK
        bigint product_id FK
    }

    ORDERS {
        bigint order_id PK
        bigint user_id FK
        timestamp order_date
        varchar order_status "PENDING|PROCESSING|SHIPPED|DELIVERED"
        double total_amount
        bigint payment_id FK,UK
    }

    ORDER_ITEMS {
        bigint order_item_id PK
        double discount
        double ordered_product_price
        int quantity
        bigint order_id FK
        bigint product_id FK
    }

    PAYMENTS {
        bigint payment_id PK
        varchar payment_method
    }
```

## Notes

- `USERS`↔`ROLES` and `USERS`↔`ADDRESSES` are `@ManyToMany` join tables (`user_roles`, `user_addresses`).
- `USERS`↔`CARTS` is `@OneToOne`; the FK `carts.user_id` is therefore unique.
- `ORDERS`↔`PAYMENTS` is `@OneToOne` with the FK on `orders.payment_id`; the payment side is the inverse (`mappedBy`).
- `PRODUCTS.seller_id` references the seller user (nullable). `USERS.products` cascades `PERSIST`/`MERGE` with `orphanRemoval = true`.
- `CART_ITEMS` and `ORDER_ITEMS` are explicit join entities carrying quantity/price snapshots.
