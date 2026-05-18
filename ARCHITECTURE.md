# WeekFlow — System Architecture

Smart Weekly Planning System built with **Angular Material** (frontend), **Spring Boot** (backend), and **MongoDB** (database).

## High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                     Angular 19 + Material UI                     │
│  (Login, Tasks, Calendar, Pomodoro, Teams, Notifications, Admin) │
└────────────────────────────┬────────────────────────────────────┘
                             │ REST + JWT (Bearer)
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│              Spring Boot 3.2 API (port 8080)                     │
│  Controllers → Services → Repositories → MongoDB                 │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                    MongoDB (weekflow database)                     │
│  users | tasks | weekly_plans | notifications | teams | ...    │
└─────────────────────────────────────────────────────────────────┘
```

## Project Structure

```
ProjectJV/
├── frontend/                 # Angular 19 + Angular Material
│   └── src/app/
│       ├── core/             # Auth, guards, interceptors, API services
│       ├── layout/           # Main shell (sidenav + toolbar)
│       └── features/         # Feature pages (tasks, calendar, …)
├── backend/                  # Spring Boot
│   └── src/main/java/com/tekup/weekflow/
│       ├── config/           # Security, Mongo, properties
│       ├── controller/       # REST endpoints
│       ├── service/            # Business logic + scheduler engine
│       ├── repository/         # Spring Data MongoDB
│       ├── model/              # Domain documents
│       ├── dto/                # Request/response objects
│       └── security/           # JWT filter + user details
└── ARCHITECTURE.md
```

## Backend Layers

| Layer | Responsibility |
|-------|----------------|
| **Controller** | HTTP mapping, validation, auth via `SecurityContext` |
| **Service** | Business rules, weekly scheduler, notifications, PDF export |
| **Repository** | MongoDB CRUD (`MongoRepository`) |
| **Model** | `@Document` entities stored in collections |

## Smart Weekly Scheduler (Rule-Based Engine)

Located in `WeeklySchedulerService`:

1. Collect open tasks (owned + shared) for the user.
2. Sort by **priority weight** (HIGH → MEDIUM → LOW), then **deadline**.
3. Initialize Monday–Sunday `DayPlan` slots (max **8h/day** configurable).
4. For each task, place work blocks backward from the deadline day toward lighter days.
5. Flag **overloaded** days and track **unscheduled** minutes.
6. `analyzePlan()` returns AI-style **recommendations** (overload, balance, free time).

## Security

- **JWT** issued on login/register (`Authorization: Bearer <token>`).
- Roles: `STUDENT`, `USER`, `ADMIN`.
- `/api/admin/**` requires `ROLE_ADMIN`.
- Passwords hashed with **BCrypt**.

## REST API Overview

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register |
| POST | `/api/auth/login` | Login |
| GET/POST/PUT/DELETE | `/api/tasks` | Task CRUD |
| GET/POST | `/api/schedule` | Weekly plan |
| GET | `/api/schedule/suggestions` | Scheduling insights |
| GET | `/api/schedule/export/pdf` | PDF report |
| GET | `/api/notifications` | Alerts |
| GET | `/api/progress` | Stats |
| POST | `/api/pomodoro/start` | Pomodoro session |
| GET/POST | `/api/teams` | Team collaboration |
| GET | `/api/admin/*` | Admin dashboard |

## Frontend (Angular Material)

| Page | Material components |
|------|---------------------|
| **Login / Register** | `mat-card`, `mat-form-field`, `mat-button` |
| **Layout** | `mat-sidenav`, `mat-toolbar`, `mat-list`, `mat-menu` |
| **Tasks** | `mat-table`, `mat-dialog`, `mat-chip`, `mat-checkbox` |
| **Calendar** | `mat-card` grid (weekly view) |
| **Dashboard** | `mat-progress-bar`, `mat-chip`, `mat-list` |
| **Pomodoro** | `mat-fab`, timer UI |
| **Admin** | `mat-table`, `mat-card` |

Theme: **azure-blue** (Material 3).

## MongoDB Collections

- `users` — accounts and roles
- `tasks` — assignments with priority, deadline, duration
- `weekly_plans` — generated day-by-day schedules
- `notifications` — deadline/overdue/reminder alerts
- `teams` — collaboration groups
- `pomodoro_sessions` — focus session history

## Configuration

**Backend** (`application.yml`):

- `spring.data.mongodb.uri` — MongoDB connection
- `weekflow.jwt.secret` — JWT signing key
- `weekflow.scheduler.max-hours-per-day` — daily cap (default 8)

**Frontend** (`environment.ts`):

- `apiUrl: http://localhost:8080/api`
