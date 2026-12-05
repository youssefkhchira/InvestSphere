# Architecture decisions

## Product boundary
InvestSphere is a Sharia-governed project marketplace prototype. Tunisia is the first intended jurisdiction. The application must not accept or custody client money until local counsel confirms the licensing model, payment/custody provider is contracted, and independent Sharia and financial controls are approved.

## Backend
- Java 25, Spring Boot 4.2.x, Spring Security 7.x, Maven.
- Modular monolith with domain-owned packages and REST controllers.
- PostgreSQL 18, Spring Data JPA, Flyway migrations; Hibernate schema mode is `validate`.
- Stateless JWT resource server. HS256 development key is configurable; production should use asymmetric signing keys held in a secret manager/KMS.
- Access JWT lifetime 15 minutes. Refresh tokens are random, one-time, hashed at rest, rotated under a database row lock, and revocable.
- Passwords are hashed with BCrypt. Privileged roles cannot be assigned during public registration.

## Frontend
- Angular 22 standalone components, strict TypeScript, feature-oriented routes.
- Signals for view state; RxJS for HTTP and refresh-token concurrency.
- Functional auth interceptor attaches bearer access tokens and attempts one refresh on protected API 401 responses.
- Tokens are held in memory in this starter. A full production deployment should move refresh-token handling to Secure, HttpOnly, SameSite cookies with CSRF protections and a carefully designed browser session model.

## Project and Sharia lifecycle
Draft -> Submitted -> Sharia review -> Approved/Rejected -> Published (admin action). Publishing is rejected unless the project has a recorded APPROVED Sharia review state. Review records include reviewer, decision, rationale, standard reference and timestamp. This is a technical workflow, not a Sharia certification. The board's approved policies, signed decisions, contract version, scope and validity period must be represented before production.

## Financial invariants (future financial module)
- Use `BigDecimal`/PostgreSQL `NUMERIC`, never floating point, for money.
- Use a double-entry ledger with balanced journal entries and immutable posted entries.
- Reverse mistakes with compensating entries; never edit/delete posted ledger lines.
- Use idempotency keys, unique provider references, database constraints and concurrency controls.
- Ledger balances are derived from journal entries, not editable wallet columns.
- No client-side calculation can authorize or settle an investment.
- Do not implement a generic "guaranteed yield" field for Musharakah or Mudarabah.

## Sharia governance
Sharia approval is scoped and versioned: contract template/version, product, underlying activity, board decision, date, conditions and validity. A generic platform badge is insufficient. The independent board defines screening thresholds, purification rules and approved contract treatment. Backend enforcement follows signed rulings and local law.

## Security and production readiness
The current local build is not production-ready. Add MFA for privileged users, account recovery, verified email, rate limits, login abuse controls, audit event storage, KYC/AML integrations, document malware scanning, secrets manager/KMS, TLS, threat modelling, backup/restore drills, external penetration testing and independent financial/Sharia audits before launch.
