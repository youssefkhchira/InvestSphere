# API v1

Base path: `/api/v1`. Protected endpoints require `Authorization: Bearer <accessToken>`.

## Authentication

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/auth/register` | Public | Register `INVESTOR` or `PROJECT_OWNER` only |
| POST | `/auth/login` | Public | Obtain access and refresh tokens |
| POST | `/auth/refresh` | Public + refresh token | Rotate one-time refresh token and issue a new access token |
| POST | `/auth/logout` | Public + refresh token | Revoke the presented refresh token |
| GET | `/auth/me` | Authenticated | Return current account profile |

Registration body: `{ "email": "person@example.com", "password": "at-least-12-chars", "fullName": "Example Person", "accountType": "INVESTOR" }`. `accountType` may be `INVESTOR` or `PROJECT_OWNER`; privileged roles cannot self-register. Registration returns the created profile only; sign in separately to obtain JWT access and refresh tokens.

## Projects

| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/projects` | Authenticated | List published projects only |
| GET | `/projects/{id}` | Authenticated | Read a published project |
| POST | `/projects` | Project owner / admin | Create a draft project |
| GET | `/projects/mine` | Project owner / admin | List projects owned by current user |
| POST | `/projects/{id}/submit` | Owner / admin | Submit draft for review |
| POST | `/projects/{id}/publish` | Admin / super admin | Publish after Sharia approval |

## Sharia project review

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/sharia/projects/{projectId}/reviews` | Sharia scholar / super admin | Record APPROVED or REJECTED decision and rationale |
| GET | `/sharia/projects/{projectId}/reviews` | Sharia scholar / admin / super admin / auditor | Review history |

A review body requires `decision`, a rationale of at least 20 characters, and a `standardReference`. This workflow is a technical control only; it does not provide a religious ruling or certificate. Production approvals must be linked to the appointed independent board's signed decision and exact contract/product version.

## Local role setup

Only `INVESTOR` and `PROJECT_OWNER` can be selected at public registration. In the local profile, an optional `SUPER_ADMIN` account can be bootstrapped from environment variables (see README). To provision a local Sharia reviewer after the real-world appointment has been confirmed, use a privileged database session to update that specific account's role to `SHARIA_SCHOLAR`. Do not expose arbitrary role assignment as a public API.

## Operations

| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/actuator/health` | Public | Health check |

## Financial endpoints intentionally absent

There are no live deposit, wallet transfer, investment settlement, withdrawal, profit-distribution or payment-provider endpoints in this release. Do not accept real money. These require the licensed custody/payment model, accounting design, Sharia approvals and independent legal/security review first.
