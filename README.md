# E-Shop

A web shop for PC components

## Tech stack

- **Backend:** Java 25, Spring Boot 3.5, Spring Security (OAuth2 resource server, JWT signed with RSA), Spring Data JPA, PostgreSQL, Flyway, springdoc-openapi
- **Frontend:** React 19, React Router, Vite, axios, react-hook-form, Bootstrap 5
- **Infrastructure:** Docker, Docker Compose

## Features

- Category tree with product listing, pagination, sorting and filters (brand, specifications, price)
- Product search
- Registration and login; JWT stored in an httpOnly, SameSite=Strict cookie
- Server-side cart, address book, checkout with a simulated payment gateway, order history
- Admin panel: create and edit products, change price and stock, activate and deactivate products
- Database schema and seed data (categories and products) managed by Flyway migrations

## Project structure

```
eshop_backend/       Spring Boot API
eshop_frontend/      React app
docker-compose.yml   keys + Postgres + backend + frontend
```

## Run with Docker

Requirements: Docker Desktop.

```bash
git clone https://github.com/Ralek018/eshop.git
cd eshop
docker compose up --build
```

- Shop: http://localhost:5173
- API docs: http://localhost:8080/swagger-ui.html
- Demo admin: `admin@example.com` / `admin123`

**To shop, register a new account on the site:** click the login icon in the header, then "Register".
The admin is a staff account: it manages products in the admin panel, but has no cart, addresses or orders.
Payment is simulated, so no real money is involved; about 1 in 5 payments is declined on purpose, and you can retry.

The RSA key pair that signs the JWTs is generated automatically on the first start and kept in a Docker volume.
Stop with `docker compose down`. Add `-v` to also delete the database and the keys.

## Run without Docker

Requirements: Java 25, Node 22+, PostgreSQL with an empty database named `eshop_db`.

1. Generate the RSA keys (on Windows, use Git Bash):
   ```bash
   mkdir -p secrets/eshop
   openssl genrsa -out secrets/eshop/keypair.pem 2048
   openssl rsa -in secrets/eshop/keypair.pem -pubout -out secrets/eshop/public.pem
   openssl pkcs8 -topk8 -inform PEM -outform PEM -nocrypt -in secrets/eshop/keypair.pem -out secrets/eshop/private_pkcs8.pem
   ```
2. Set the backend environment variables:

   | Variable | Value |
   |---|---|
   | `ESHOP_USERNAME` | database user |
   | `ESHOP_PASSWORD` | database password |
   | `RSA_PUBLIC_KEY` | `file:/absolute/path/to/secrets/eshop/public.pem` |
   | `RSA_PRIVATE_KEY` | `file:/absolute/path/to/secrets/eshop/private_pkcs8.pem` |

3. Start the backend:
   ```bash
   cd eshop_backend
   ./mvnw spring-boot:run
   ```
4. Start the frontend:
   ```bash
   cd eshop_frontend
   npm install
   npm run dev
   ```
