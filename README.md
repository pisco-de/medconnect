# MedConnect

[![CI](https://github.com/pisco-de/medconnect/actions/workflows/ci.yml/badge.svg)](https://github.com/pisco-de/medconnect/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

> Appointment booking & teleconsultation platform. Role-based (doctor / patient / admin),
> conflict-safe scheduling, built with **Spring Boot + Spring Security**.

## Status

**Phase 1 (this repo):** authentication with roles (RBAC), doctor profiles, availability
slots with overlap detection, and conflict-safe appointment booking / cancellation.

🚧 **Planned:** real-time chat & video (WebSocket / WebRTC), email/SMS reminders, prescriptions.

## Features

| Status | Feature |
|--------|---------|
| ✅ | JWT auth with roles: **PATIENT / DOCTOR / ADMIN** (method-level `@PreAuthorize`) |
| ✅ | Doctor profiles (specialty, bio); browse & filter doctors |
| ✅ | Availability slots with **overlap detection** |
| ✅ | **Conflict-safe booking** (optimistic locking, no double-booking) |
| ✅ | Cancellation reopens the slot |
| 🚧 | Real-time chat (WebSocket) + video (WebRTC) |
| 🚧 | Email / SMS reminders, prescriptions (PDF) |

## Tech stack

- **Backend:** Java 21, Spring Boot 3, Spring Security (JWT + RBAC), Spring Data JPA, Flyway
- **Database:** PostgreSQL
- **Docs:** OpenAPI / Swagger UI
- **DevOps:** Docker, Docker Compose, GitHub Actions

## Quick start

```bash
docker compose up --build          # Postgres + backend on :8080
# Swagger UI: http://localhost:8080/swagger-ui.html
```

## API (Phase 1)

| Method | Path | Description | Role |
|--------|------|-------------|------|
| POST | `/api/v1/auth/register` | Register (`role`: PATIENT/DOCTOR) | — |
| POST | `/api/v1/auth/login` | Authenticate | — |
| GET | `/api/v1/doctors?specialty=` | Browse doctors | any |
| PUT | `/api/v1/doctors/me` | Update my profile | DOCTOR |
| POST | `/api/v1/availability` | Create a slot | DOCTOR |
| GET | `/api/v1/availability?doctorId=&onlyOpen=` | List slots | any |
| DELETE | `/api/v1/availability/{id}` | Remove an open slot | DOCTOR |
| POST | `/api/v1/appointments` | Book a slot | PATIENT |
| GET | `/api/v1/appointments` | My appointments | any |
| POST | `/api/v1/appointments/{id}/cancel` | Cancel (reopens slot) | party |

## Business rules

- A doctor's slots may not **overlap**; booking a slot that isn't `OPEN` returns **409**.
- Slots carry an optimistic-lock `version`, so two patients racing for the same slot can't
  both win — the loser gets **409**.
- Cancelling a booked appointment flips the slot back to `OPEN`.

## License

MIT © Papa Mbaye Ndoye
