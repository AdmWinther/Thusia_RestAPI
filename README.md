# Thusia REST API — Backend Orchestration Service

The core backend of [Thusia](https://github.com/AdmWinther/Thusia-architecture), an email-masking platform. This Spring Boot service is the **integration hub** of the system: it orchestrates user signup, email verification, and mask-email lifecycle across three independent systems — the CRM, the CMS, and the mail server.

See the [architecture showcase repo](https://github.com/AdmWinther/Thusia-architecture) for the full system design (Terraform/AWS infrastructure, Docker Compose stack, reverse proxy, mail server).

## What it does

```
        Joomla (public site)                Apache James (mail server)
              │  signup/verify                    ▲  create mask mailbox
              ▼                                   │
        ┌─────────────────────────────────────────┴───┐
        │              Thusia REST API                 │
        │   validation · HMAC signature verification   │
        │   OAuth2 client-credentials flow to CRM      │
        └──────────────────────┬───────────────────────┘
                               ▼
                        SuiteCRM (user & account data)
```

- **Signup flow:** receives signup requests from the public site, validates input, creates the account in SuiteCRM via its REST API (OAuth2 client-credentials authentication)
- **Email verification:** confirms verification links, provisions the verified user in Joomla through its user API
- **Mask email management:** creates mask mailboxes in the Apache James mail server and registers them in the CRM, linking masks to user accounts
- **Request integrity:** verifies HMAC-SHA256 signatures on incoming requests

## Tech stack

- **Java 17 / Spring Boot** — REST controllers, dependency injection, externalized configuration
- **Gson** with custom deserializers for the CRM's JSON:API-style responses
- **Docker** — containerized with `eclipse-temurin:17`
- **GitHub Actions** — CI/CD pipeline (see below)

## Configuration

All credentials and environment-specific values are injected as environment variables — nothing sensitive lives in the codebase:

| Variable | Purpose |
|---|---|
| `CRM_API_ServerUrl` / `CRM_API_AuthenticationUrl` | SuiteCRM endpoint |
| `CRM_API_AuthenticationClientId` / `...ClientSecret` | OAuth2 client credentials |
| `JOOMLA_API_TOKEN` | Joomla user-provisioning API |
| *(mail server connection parameters)* | Apache James integration |

## CI/CD pipeline

Every push to `master` triggers a two-stage GitHub Actions workflow:

1. **Build** — Maven package → Docker image build → push to Docker Hub
2. **Deploy** — SSH to the server, pull the new image, replace the running container, install the TLS certificate into the JVM truststore, restart

All credentials (Docker Hub, server SSH key) are handled through GitHub Actions Secrets.

## Running locally

```bash
# build
./mvnw clean package

# run (supply your own environment values)
docker build -t thusia-restapi .
docker run -p 8080:8080 \
  -e CRM_API_ServerUrl=... \
  -e CRM_API_AuthenticationClientId=... \
  -e CRM_API_AuthenticationClientSecret=... \
  -e JOOMLA_API_TOKEN=... \
  thusia-restapi
```

## Status & roadmap

Functional and deployable; the product is pre-launch. Known technical debt, in priority order:

- Connect a dedicated database for this backend and store user credentials in that database rather than relying on SuiteCRM.
- Introduce a logging framework (SLF4J/Logback) to replace console output
- Use Singletod design pattern for the token this code uses for communicationg with the SuiteCRM.
- Improve the HTML Get/Post request structure.

---

**Author:** Adam Winther — [github.com/AdmWinther](https://github.com/AdmWinther) · Part of the Thusia project.
