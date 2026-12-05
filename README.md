# InvestSphere

InvestSphere is a locally runnable full-stack foundation for a Sharia-governed project marketplace. It is **not** a licensed investment, crowdfunding, payment or custody service. Do not accept real funds or represent projects as Sharia-certified based solely on this code.

## Technology

- Java 25, Spring Boot 4.2.x, Spring Security 7.x, Maven 3.9+
- PostgreSQL 18, Spring Data JPA and Flyway
- Angular 22, strict TypeScript 6, RxJS 7, Signals
- Docker Engine + Docker Compose (for local PostgreSQL)

## Repository layout

```text
backend/        Spring Boot modular monolith
frontend/       Angular standalone application
infrastructure/ Local deployment assets (extend as needed)
docs/           Architecture and API contracts
scripts/        Ubuntu setup and local run helpers
docker-compose.yml
```

## Ubuntu prerequisites

### 1. Java 25 and Maven

Install Maven and common tools:

```bash
sudo apt update
sudo apt install -y maven git curl unzip ca-certificates
```

Install a JDK 25 distribution (Ubuntu's default OpenJDK depends on the release). SDKMAN is one option:

```bash
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"
sdk list java
# Choose an available JDK 25 identifier from the list:
sdk install java <jdk-25-identifier>
sdk use java <jdk-25-identifier>
```

Verify:

```bash
java -version   # must report 25
mvn -version    # Maven 3.9+
```

### 2. Node.js and Angular CLI

Install Node.js 22.22.3+ in the supported Angular 22 range (or a supported Node 24 release) using a trusted Node version manager. Then:

```bash
node -v
npm -v
npm install -g @angular/cli@^22
ng version
```

Angular 22's supported Node/TypeScript/RxJS matrix is authoritative: https://angular.dev/reference/versions

### 3. PostgreSQL

**Recommended: Docker Compose** (no native PostgreSQL installation needed):

```bash
docker --version
docker compose version
docker compose up -d postgres
docker compose ps
```

The local database is `investsphere`, username `investsphere`, password `investsphere_dev_only`, exposed on host port `5433` (container port `5432`). These credentials are development-only.

**Alternative: native PostgreSQL on Ubuntu**

```bash
sudo apt install -y postgresql postgresql-contrib
sudo systemctl enable --now postgresql
sudo -u postgres psql
```

In `psql`:

```sql
CREATE USER investsphere WITH PASSWORD 'investsphere_dev_only';
CREATE DATABASE investsphere OWNER investsphere;
\q
```

Do not run Docker and native PostgreSQL on the same host port at the same time.

## Run the backend

```bash
cd backend
mvn spring-boot:run
```

The default `local` profile connects to PostgreSQL using the development credentials in `docker-compose.yml`. Start PostgreSQL first; no `.env` file or environment setup is required. Flyway applies the schema migrations and Hibernate validates the database schema. The default local JWT signing key is for development only.

To use different database credentials or a non-local environment, set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, and a strong base64-encoded `JWT_SECRET` in the shell before running Maven.

Backend: http://localhost:8080  
Health: http://localhost:8080/actuator/health

Flyway applies `V1` and `V2` migrations, with Hibernate validating the schema.

## Run the frontend

In another terminal:

```bash
cd frontend
npm install
npm start
```

Frontend: http://localhost:4200. The Angular development server proxies `/api` to `http://localhost:8080`.

## First use

Open `/register` and create an Investor or Project Owner account. Or use the API:

```bash
curl -i -X POST http://localhost:8080/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"investor@example.com","password":"ChangeMe123!","fullName":"Demo Investor","accountType":"INVESTOR"}'
```

After registering, sign in to receive JWT access and refresh tokens.

Login:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"investor@example.com","password":"ChangeMe123!"}'
```

The response contains an access token and a refresh token. Refresh tokens are rotated on every refresh and stored hashed in PostgreSQL. Keep both tokens private. The frontend keeps them in memory; refreshing the browser page requires signing in again in this local starter.

For an optional local super-admin account, set `BOOTSTRAP_SUPER_ADMIN_EMAIL` and a unique `BOOTSTRAP_SUPER_ADMIN_PASSWORD` of at least 16 characters in the shell before running Maven. The bootstrap runs only with the `local` Spring profile and creates the account only if the email does not already exist. Never enable this mechanism in production. To provision a Sharia reviewer locally after confirming the scholar's appointment, create their account normally and, using a privileged database session, explicitly update that one account: `UPDATE app_users SET role = 'SHARIA_SCHOLAR' WHERE email = 'scholar@example.com';`. This role is never self-selectable.

## Implemented in this release

- Spring Boot application, Maven build, PostgreSQL local configuration and Flyway migrations.
- JWT access tokens, issuer validation, BCrypt password hashing and Spring Security 7 resource-server validation.
- Investor/project-owner self-registration; privileged roles cannot self-register. Optional local-profile super-admin bootstrap via environment variables.
- Hashed refresh-token persistence, one-time rotation and revocation.
- Public listing of published projects; owner draft creation and submission.
- Sharia reviewer workflow with immutable decision history and publication gate.
- Angular login/registration, JWT-protected dashboard and projects, and a role-guarded project-owner draft/submission workflow.
- Project-owner UI calls the matching `/api/v1/projects` create, `/mine`, and `/{id}/submit` endpoints.
- Domain lifecycle tests for project submission/review/publication.

## Not implemented / not authorized for real money

- No live deposits, custody, wallet transfers, investments, withdrawals or payouts.
- No double-entry ledger, payment provider, campaign close/escrow or distribution engine yet.
- No KYC/AML provider, identity document handling or verified email.
- No complete Sharia board meeting/signature/certificate lifecycle, activity screening ratios or purification calculations.
- No production-grade browser session/HttpOnly refresh-cookie flow, MFA, rate limiting, secret manager or independent security audit.

These are deliberate boundaries. They require approved financial contracts, Tunisian legal/regulatory review, a licensed payment/custody partner, Sharia-board rulings and dedicated testing before implementation or launch.

## Build and test

Backend:

```bash
cd backend
mvn clean verify
```

Frontend:

```bash
cd frontend
npm ci   # after package-lock.json is generated/committed; otherwise npm install
npm run build
```

## Useful local commands

```bash
docker compose logs -f postgres
docker compose down                 # preserves data volume
docker compose down -v              # DELETES local PostgreSQL data
```

See `docs/API.md` and `docs/ARCHITECTURE.md` for endpoint and design details.
