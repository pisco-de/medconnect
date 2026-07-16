# MedConnect

[![CI](https://github.com/pisco-de/medconnect/actions/workflows/ci.yml/badge.svg)](https://github.com/pisco-de/medconnect/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

> Appointment booking & teleconsultation platform. Role-based (doctor / patient / admin),
> conflict-safe scheduling, built with **Spring Boot + Spring Security**.

## Status

**Phase 1:** authentication with roles (RBAC), doctor profiles, availability slots with overlap
detection, and conflict-safe appointment booking / cancellation.

**Phase 2 (real-time):** per-appointment **chat** over WebSocket/STOMP and **WebRTC signaling**
for video, with JWT auth on the WebSocket connection and appointment-membership authorization.

🚧 **Planned:** online presence (Redis), email/SMS reminders, prescriptions.

## Features

| Status | Feature |
|--------|---------|
| ✅ | JWT auth with roles: **PATIENT / DOCTOR / ADMIN** (method-level `@PreAuthorize`) |
| ✅ | Doctor profiles (specialty, bio); browse & filter doctors |
| ✅ | Availability slots with **overlap detection** |
| ✅ | **Conflict-safe booking** (optimistic locking, no double-booking) |
| ✅ | Cancellation reopens the slot |
| ✅ | Real-time chat (WebSocket/STOMP) + WebRTC signaling, JWT-secured |
| 🚧 | Online presence (Redis), email/SMS reminders, prescriptions (PDF) |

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
| GET | `/api/v1/appointments/{id}/messages` | Chat history | party |

### Real-time (WebSocket / STOMP at `/ws`)

Authenticate the STOMP `CONNECT` frame with `Authorization: Bearer <jwt>`. Only an appointment's
doctor or patient may subscribe/send on its destinations.

| Kind | Send to | Subscribe to |
|------|---------|--------------|
| Chat | `/app/appointments/{id}/chat` | `/topic/appointments/{id}` |
| WebRTC signaling | `/app/appointments/{id}/signal` | `/topic/appointments/{id}/signal` |

## Business rules

- A doctor's slots may not **overlap**; booking a slot that isn't `OPEN` returns **409**.
- Slots carry an optimistic-lock `version`, so two patients racing for the same slot can't
  both win — the loser gets **409**.
- Cancelling a booked appointment flips the slot back to `OPEN`.

## License

MIT © Papa Mbaye Ndoye
