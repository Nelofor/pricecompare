# PriceCompare

A full-stack product-price comparison starter:
- React + Vite + Tailwind-style CSS (custom CSS, no UI dependency)
- Java 21 + Spring Boot 3.4
- PostgreSQL
- Demo/mock platform adapters enabled by default
- Provider adapter interfaces for authorized live integrations

## Important reality about live prices
This project is publicly deployable, but it does **not** pretend that every retailer offers a public API. Mock adapters return clearly labelled demo data. Live integrations require credentials, approval, or a commercial data-provider contract:
- Flipkart: affiliate/API access and credentials, subject to current program eligibility and terms.
- Amazon: Product Advertising API access, qualifying account/eligibility and credentials; follow its usage, display, and refresh rules.
- Blinkit, Swiggy Instamart, Zepto, BigBasket: no general public third-party product-price API is assumed. Obtain a written partner/API arrangement or use a reputable licensed data provider. Do not scrape private app endpoints or bypass access controls.
- Other retailers: add only documented, authorized integrations.

Prices depend on PIN code, stock, seller, offers, quantity, and delivery fees. The API marks demo values as `DEMO`; never display them as live prices.

## Requirements
- Java 21
- Maven 3.9+
- Node.js 20+
- Docker Desktop (easy PostgreSQL setup), or PostgreSQL 15+

## Run locally

### 1. Start PostgreSQL
```bash
docker compose up -d postgres
```

### 2. Start backend
```bash
cd backend
cp .env.example .env
# Set values if needed; defaults work with docker-compose.
mvn spring-boot:run
```
Backend: http://localhost:8080
Health: http://localhost:8080/actuator/health

### 3. Start frontend
```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```
Open http://localhost:5173

Try searches such as `iphone 16`, `milk`, `wireless earbuds`. Results are demo data until live providers are configured.

## API
- `GET /api/v1/products/search?q=iphone&pinCode=520001`
- `GET /api/v1/products/{id}`
- `GET /api/v1/prices/compare?productId=1&pinCode=520001`
- `GET /api/v1/prices/history?productId=1`

Search response includes source, dataMode (`DEMO` or `LIVE`), currency, availability, URL, and `fetchedAt`.

## Database
Flyway creates:
- `products`
- `price_observations`

The app stores normalized products and price observations. The first search seeds a small demo catalogue and records demo observations. In production, configure retention and provider refresh schedules.

## Configure live providers
See `backend/src/main/java/com/pricecompare/integration/README.md`.
Credentials belong in backend environment variables / secret manager only. Never put retailer secrets in React `.env` or commit them.

## Deploy free-tier (limits apply)
- Frontend: Vercel (import `frontend/`, set `VITE_API_BASE_URL` to your backend URL).
- Backend: Render Docker web service (use `backend/Dockerfile`).
- Database: Neon PostgreSQL (set `SPRING_DATASOURCE_URL`, username and password in Render environment).
- Add `APP_CORS_ALLOWED_ORIGINS` with your Vercel URL.
- Set `APP_DEMO_MODE=true` until authorized provider credentials are configured.

Free tiers can sleep, pause, change limits, or become unavailable. A public URL does not guarantee production-grade uptime or real-time data.

## Production checklist
- Set a strong `APP_API_KEY` or implement user authentication/rate limiting before opening costly live provider APIs.
- Add rate limiting, monitoring, provider timeouts/retries, privacy policy, terms, and data-provider compliance.
- Use HTTPS, secret manager, backups, and database retention.
- Validate product identity (model, pack size, quantity, variant) before comparing.
- Show timestamp and data mode for every price.
