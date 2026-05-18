# INTERNspaceX

Production-ready internship collaboration platform built on Spring Boot, Angular, MongoDB, JWT, and WebSocket/STOMP.

## Architecture

```
frontend/          Angular 19 + Material + TailwindCSS
backend/           Spring Boot 3.2 + MongoDB + JWT + STOMP
```

### Backend packages (`com.tekup.weekflow`)

| Layer | Responsibility |
|-------|----------------|
| `model` | User, Team, Task, TeamFile, Report, ChatMessage, Notification |
| `repository` | MongoDB repositories |
| `service` | Business logic, scoring, team access, real-time push |
| `controller` | REST APIs |
| `config` | Security, WebSocket, MongoDB |
| `security` | JWT filter + STOMP channel interceptor |

### Roles

- **ADMIN** – full user/team management, access all resources
- **ENGINEER** – supervise teams, assign/approve tasks
- **STUDENT** – team member; can be **team leader**

## Prerequisites

- Java 17+
- Node.js 18+
- MongoDB running on `mongodb://localhost:27017`

## Run backend

```bash
cd backend
mvn spring-boot:run
```

API base: `http://localhost:8080/api`  
WebSocket: `http://localhost:8080/ws` (SockJS + STOMP)

## Run frontend

```bash
cd frontend
npm install
npm start
```

App: `http://localhost:4200`

## Key API endpoints

### Auth
- `POST /api/auth/register` – register
- `POST /api/auth/login` – login (returns JWT + score + team info)

### Admin (`ROLE_ADMIN`)
- `GET/POST/PUT/DELETE /api/admin/users`
- `GET/POST/PUT/DELETE /api/admin/teams`
- `POST /api/admin/users/{userId}/team/{teamId}?leader=true`
- `POST /api/admin/teams/{teamId}/leader/{userId}`

### Team workspace
- `GET/POST /api/teams/{teamId}/files` – list/upload
- `GET /api/teams/{teamId}/files/{fileId}/download`
- `GET/POST /api/reports?teamId=`
- `GET/POST /api/chat/{teamId}`
- `GET/POST /api/team-tasks?teamId=`
- `PATCH /api/team-tasks/{id}/status?status=DONE`
- `POST /api/team-tasks/{id}/approve`

### Leaderboard & dashboard
- `GET /api/leaderboard?teamId=`
- `GET /api/intern-dashboard`

### WebSocket topics
- `/topic/notifications/{userId}`
- `/topic/chat/{teamId}`

Connect with header: `Authorization: Bearer <token>`

## Score rules

| Action | Points |
|--------|--------|
| Complete task | +10 |
| Upload report | +5 |
| Upload file | +2 |
| Task approval by engineer | +5 |

## Example: create user (admin)

```http
POST /api/admin/users
Authorization: Bearer <admin-token>
Content-Type: application/json

{
  "fullName": "Jane Student",
  "email": "jane@internspacex.com",
  "password": "SecurePass123!",
  "role": "STUDENT",
  "teamId": "<team-id>"
}
```

## Example: login response

```json
{
  "token": "eyJ...",
  "userId": "...",
  "email": "jane@internspacex.com",
  "fullName": "Jane Student",
  "role": "STUDENT",
  "score": 15,
  "teamLeader": true,
  "teamId": "..."
}
```

## Security

- JWT on all REST endpoints (except `/api/auth/**`)
- Team-scoped file/chat/report access via `TeamAccessService`
- Admin bypasses team checks
- STOMP CONNECT requires valid JWT

## File uploads

Stored under `./uploads/{teamId}/` (configurable via `weekflow.upload.dir` in `application.yml`).
