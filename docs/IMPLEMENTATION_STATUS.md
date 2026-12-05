# Implementation status

## Delivered in this local MVP

| Capability | Status |
|---|---|
| Spring Boot + Maven project | Implemented; build not executed in this environment |
| PostgreSQL + Flyway schema | Implemented; database migration not executed here |
| JWT access-token issue/validation | Implemented |
| Hashed refresh-token rotation/revocation | Implemented |
| Investor/project-owner registration | Implemented |
| Local-only super-admin bootstrap | Implemented |
| Public project discovery | Implemented |
| Project-owner draft and submission | Implemented |
| Sharia reviewer decision history | Implemented; append-only DB trigger |
| Sharia approval publication gate | Implemented |
| Angular login/registration | Implemented |
| Angular protected routes and RxJS refresh retry | Implemented |

## Not delivered yet

- User profile editing, email verification, password reset, MFA, and privileged role administration UI.
- Full project due diligence, document upload, analyst workflow and board meeting/signature management.
- Campaign terms, fundraising windows, minimum/maximum raise, investor eligibility and closing.
- Investment contract generation and digital signatures.
- Double-entry ledger, segregated client-money/custody integration, payment reconciliation and refunds.
- Musharakah/Mudarabah-specific capital, loss, profit, reserve, and distribution accounting.
- KYC/AML screening provider, sanctions/PEP checks, transaction monitoring and reporting.
- Investor portfolio, project reporting, complaints and dispute handling.
- Production deployment, observability, disaster recovery, penetration testing and compliance certification.

These are not simple CRUD extensions. Each requires approved domain specifications, legal review, Sharia-board rulings, financial controls and dedicated tests. Real-money functionality remains intentionally absent.

## Verification status

Static JSON and Maven POM XML parsing passed. The environment used to prepare this archive had Java 21 (project targets Java 25), Node 22.16 (below the Angular 22 minimum selected in `.nvmrc`), and no Maven, Docker or PostgreSQL executables. Consequently, Maven compilation/tests, Angular installation/build, Flyway execution and end-to-end tests were not run. Run the commands in the root README on the target Ubuntu machine before treating the project as build-verified.
