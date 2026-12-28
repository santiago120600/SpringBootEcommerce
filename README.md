# Springecom

A Spring Boot REST API for an e-commerce backend. It provides JWT cookie-based authentication with role-based access (`USER`, `SELLER`, `ADMIN`), product and category management, a per-user shopping cart, addresses, and orders.

## Tech stack

- Java 21
- Spring Boot 4.1.2 (Web MVC, Data JPA, Security, Validation)
- H2 in-memory database (with H2 console)
- JWT via JJWT
- ModelMapper, Lombok
- springdoc OpenAPI / Swagger UI
- JUnit 5 + Mockito (Spring Boot test starters)

## Getting started

### Prerequisites

- JDK 21+
- No external Maven installation needed (Maven Wrapper included)

### Run the application

```bash
# Windows
mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

The API starts on `http://localhost:8080`.

Useful URLs:

| URL | Description |
| --- | --- |
| `http://localhost:8080/swagger-ui/index.html` | Swagger UI |
| `http://localhost:8080/v3/api-docs` | OpenAPI JSON |
| `http://localhost:8080/h2-console` | H2 console (JDBC URL: `jdbc:h2:mem:test`, username `sa`, empty password) |

On startup, `INSERT_QUERY.sql` seeds users, categories, products, payments, orders and addresses. `WebSecurityConfig` also creates roles and sample accounts:

| Username | Password | Roles |
| --- | --- | --- |
| `user1` | `password1` | `ROLE_USER` |
| `seller1` | `password2` | `ROLE_SELLER` |
| `admin` | `adminPass` | `ROLE_USER`, `ROLE_SELLER`, `ROLE_ADMIN` |

### Run tests

```bash
# Windows
mvnw.cmd test

# macOS / Linux
./mvnw test
```

## Authentication

Authentication uses a JWT stored in an HttpOnly cookie named `jwtCookie` (configurable). Sign in to receive the cookie, then send it with subsequent requests via `curl -b "jwtCookie=..."` or a cookie jar (`curl -c cookies.txt` / `-b cookies.txt`).

```bash
# Sign in and save the cookie
curl -c cookies.txt -X POST http://localhost:8080/api/auth/signin \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"adminPass"}'

# Use the cookie
curl -b cookies.txt http://localhost:8080/api/auth/user

# Sign up (roles: admin, seller, or omitted for user)
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"username":"newuser","email":"new@example.com","password":"password123","role":["user"]}'
```

## API reference

Pagination query parameters on list endpoints default to `pageNumber=0`, `pageSize=50`, `sortBy=<id field>`, `sortOrder=asc` (`asc` / `desc`). Paginated responses use `ResponseWrapper` (`content`, `pageNumber`, `pageSize`, `totalElements`, `totalPages`, `lastPage`) and support resource-specific filters listed below.

### Authentication (`/api/auth`)

| Method | Path | Auth | Description |
| --- | --- | --- | --- |
| POST | `/signin` | Public | Authenticate and set the `jwtCookie` cookie |
| POST | `/signup` | Public | Register a new user |
| GET | `/username` | Authenticated | Return the current username |
| GET | `/user` | Authenticated | Return current user id, username and roles |
| POST | `/signout` | Public | Clear the `jwtCookie` cookie |

### Categories

| Method | Path | Auth | Description |
| --- | --- | --- | --- |
| GET | `/api/public/categories` | Public | List categories (paginated) |
| GET | `/api/public/categories/{id}` | Public | Get a category by id |
| POST | `/api/admin/category` | Admin | Create a category `{"categoryName": "..."}` |
| PUT | `/api/admin/categories/{id}` | Admin | Update a category |
| DELETE | `/api/admin/categories/{id}` | Admin | Delete a category |

### Products

| Method | Path | Auth | Description |
| --- | --- | --- | --- |
| GET | `/api/public/products` | Public | List products (paginated, sortable) |
| GET | `/api/public/products/{productId}` | Public | Get a product by id (id is read as the `productId` query parameter) |
| GET | `/api/public/categories/{categoryId}/products` | Public | List products in a category |
| GET | `/api/public/products/keyword/{keyword}` | Public | Search products by name (case-insensitive) |
| POST | `/api/admin/categories/{categoryId}/product` | Admin | Create a product in a category |
| PUT | `/api/admin/products/{productId}` | Admin | Update a product |
| PUT | `/api/public/products/{productId}/image` | Public | Upload a product image (`multipart/form-data`, field `image`) |
| DELETE | `/api/admin/products/{productId}` | Admin | Delete a product |
| GET | `/api/seller/products` | Authenticated | List products owned by the logged-in user |

Product body fields: `productName` (required, min 3 chars), `description` (max 500 chars), `quantity` (required, >= 0), `price` (required, > 0), `discount` (required, >= 0). `specialPrice` is computed as `price - price * discount / 100`. Uploaded images are stored in the `images/` directory with a generated file name.

### Cart

All cart endpoints require authentication and operate on the authenticated user's cart unless a `cartId` is supplied.

| Method | Path | Description |
| --- | --- | --- |
| POST | `/api/carts/products/` | Add items `{"items":[{"productId":1,"quantity":2}]}` |
| GET | `/api/carts` | List all carts (paginated) |
| GET | `/api/carts/users/cart` | Get the current user's cart |
| PATCH | `/api/carts/{cartId}/products/{productId}` | Set item quantity `{"quantity": 2}` |
| GET | `/api/carts/{cartId}/products/count` | Count products in a cart |
| DELETE | `/api/carts/{cartId}/product/{productId}` | Remove one product from a cart |
| DELETE | `/api/carts/{cartId}/products` | Remove several products `{"productIds":[1,2]}` |
| DELETE | `/api/carts/{cartId}/clear` | Clear a cart |

### Addresses

All address endpoints require authentication.

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/addresses` | List all addresses (paginated; filters `street`, `buildingName`, `city`, `state`, `country`, `zipCode`) |
| GET | `/api/addresses/{addressId}` | Get an address by id |
| GET | `/api/users/addresses` | List the current user's addresses (paginated; same filters) |
| POST | `/api/addresses` | Create an address for the current user |
| PUT | `/api/addresses/{addressId}` | Update an address |
| DELETE | `/api/addresses/{addressId}` | Delete an address |

Address body fields: `street`, `buildingName`, `city`, `state`, `country`, `zipCode` (all required).

### Orders

All order endpoints require authentication. Users can read, update, and delete only their own orders; admins can access any order. The all-orders list is restricted to admins through `/api/admin/**`.

| Method | Path | Auth | Description |
| --- | --- | --- | --- |
| POST | `/api/orders` | Authenticated | Create an order for the current user |
| GET | `/api/orders` | Authenticated | List the current user's orders (paginated; filters `orderStatus`, `paymentMethod`) |
| GET | `/api/orders/{orderId}` | Owner or admin | Get an order by id |
| GET | `/api/admin/orders` | Admin | List all orders (paginated; filters `orderStatus`, `paymentMethod`) |
| PUT | `/api/orders/{orderId}` | Owner or admin | Update order status, address, and payment details |
| DELETE | `/api/orders/{orderId}` | Owner or admin | Delete an order, its items, and payment |

Order lists default to `sortBy=orderId`. `orderStatus` filters by enum name (`PENDING`, `PROCESSING`, `SHIPPED`, `DELIVERED`, case-insensitive); `paymentMethod` is a partial, case-insensitive filter.

Create body fields: `cart_id`, `address_id`, `paymentMethod`, and optional `pgPaymentId`, `pgStatus`, `pgResponseMessage`, `pgName`. The cart and address must belong to the caller, the cart must not be empty, stock is checked and deducted, and totals are calculated from the cart's products using each product's `specialPrice`. Order items are created from the cart's products, then the cart is cleared.

Update body fields: `orderStatus`, `address_id`, `paymentMethod`, `pgPaymentId`, `pgStatus`, `pgResponseMessage`, `pgName`.

## Configuration

Settings live in `src/main/resources/application.properties`:

| Property | Default | Purpose |
| --- | --- | --- |
| `spring.datasource.url` | `jdbc:h2:mem:test` | In-memory H2 database |
| `spring.sql.init.data-locations` | `classpath:INSERT_QUERY.sql` | Seed data |
| `spring.app.jwt.secret` | (in file) | JWT signing secret — replace for real deployments |
| `spring.app.jwt.expirationMs` | `3600000` | JWT lifetime (1 hour) |
| `spring.app.jwt.cookie-name` | `jwtCookie` | Auth cookie name |
| `spring.app.jwt.cookie.expirationSec` | `86400` | Cookie lifetime (24 hours) |

## Project structure

```
src/main/java/com/ecommerce/springecom/
  config/        App constants, ModelMapper bean, OpenAPI security config
  controller/    Auth, Product, Category, Cart, Address, Order REST controllers
  exceptions/    GlobalExceptionHandler, APIException, ResourceNotFoundException
  model/         JPA entities (User, Role, Product, Category, Cart, CartItem, Order, ...)
  payload/       Request/response DTOs
  repository/    Spring Data JPA repositories
  security/      Security filter chain, JWT filter/utils, UserDetails, auth DTOs
  service/       Business logic and image file storage
  util/          Auth helpers, filtering, pagination validation, sorting helpers
src/main/resources/
  application.properties
  INSERT_QUERY.sql
src/test/java/   Unit and integration tests
docs/            Notes on JPA cascade/orphan removal, transactions, ER diagram
```

## Docs

- [`docs/er-diagram.md`](docs/er-diagram.md) — entity relationship diagram