# Inventory Management

REST API for inventory control with products, categories, suppliers, stock movements, token authentication, idempotent writes and rate limiting.

## What this project delivers

- User registration and login with opaque bearer tokens
- Bootstrap admin account for first access
- Category and supplier management
- Product catalog with stock levels and reorder threshold
- Stock movement history for inbound, outbound and adjustment events
- Idempotency for write endpoints through `Idempotency-Key`
- Aspect-based rate limiting aligned with the existing project style
- Fetch-join product and movement queries to avoid `N+1`
- OpenAPI documentation and a GitHub-ready README

## Domain model

- `users`
- `categories`
- `suppliers`
- `products`
- `stock_movements`
- `auth_tokens`
- `idempotency_records`

## Running locally

### Database

Default PostgreSQL settings:

- Database: `inventory_management`
- User: `inventory_management`
- Password: `inventory_management`

Override if needed:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/inventory_management"
$env:DB_USERNAME="inventory_management"
$env:DB_PASSWORD="inventory_management"
```

### Admin bootstrap

The app creates this admin on first boot:

- Email: `admin@inventory.local`
- Password: `ChangeMe123!`

### Start

```powershell
$env:MAVEN_USER_HOME="$PWD/.m2"
.\mvnw.cmd spring-boot:run
```

## API docs

- Swagger UI: `http://localhost:8080/docs`
- OpenAPI JSON: `http://localhost:8080/api-docs`

## Main endpoints

### Authentication

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`

### Categories

- `POST /api/categories`
- `GET /api/categories`

### Suppliers

- `POST /api/suppliers`
- `GET /api/suppliers`

### Products

- `POST /api/products`
- `PUT /api/products/{id}`
- `GET /api/products`
- `GET /api/products/{id}`
- `GET /api/products/low-stock`

### Stock movements

- `POST /api/stock-movements`
- `GET /api/stock-movements`
- `GET /api/stock-movements/product/{productId}`

## Notes for GitHub reviewers

- Schema versioning lives in `src/main/resources/db/migration`
- Security is stateless and token-based
- Product and movement queries are fetch-joined to avoid lazy loading cascades
- Tests cover the main inventory flow and auth rate limiting
