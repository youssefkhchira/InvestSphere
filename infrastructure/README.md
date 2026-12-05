# Local infrastructure

The root `docker-compose.yml` provisions PostgreSQL 18 for local development. Application services are intentionally run natively during development:

- Backend: Maven/Spring Boot from IntelliJ IDEA or terminal.
- Frontend: Angular CLI development server.
- Database: PostgreSQL via Docker Compose or a native Ubuntu service.

Redis, RabbitMQ, object storage, monitoring, and deployment manifests are intentionally deferred until a concrete feature needs them. Avoid adding infrastructure without a defined operational requirement.
