# School Room Booking

[Versione italiana](./README.it.md)

A small full stack booking system for school rooms and laboratories.

The backend is a Java Spring Boot REST API with in-memory storage only.
The frontend is an Angular application styled with Bootstrap and prepared for static deployment on Vercel.
Vercel is used for the frontend only; the Spring Boot API must run on a separate host.

## Stack

- Java 17
- Spring Boot
- Maven
- Angular
- Bootstrap

## Main features

- CRUD for rooms and laboratories
- CRUD for reservations
- Reservation filters by date, room, room type, and status
- Cancellation endpoint for active reservations
- Validation and JSON error responses
- Seed data loaded on startup
- In-memory persistence only

## Repository layout

```text
school-room-booking/
├── backend/
└── frontend/
```

## Run locally

### Backend

```bash
cd backend
mvn spring-boot:run
```

The API runs on `http://localhost:8080`.

### Frontend

```bash
cd frontend
npm install
npm start
```

The app runs on `http://localhost:4200`.

## Important note

All data lives only in memory on the backend.
Rooms and reservations disappear when the application stops or restarts.

## Main API endpoints

### Rooms

- `GET /api/rooms`
- `GET /api/rooms/{id}`
- `POST /api/rooms`
- `PUT /api/rooms/{id}`
- `DELETE /api/rooms/{id}`

### Reservations

- `GET /api/reservations`
- `GET /api/reservations/{id}`
- `POST /api/reservations`
- `PUT /api/reservations/{id}`
- `DELETE /api/reservations/{id}`
- `PATCH /api/reservations/{id}/cancel`

## Frontend deployment on Vercel

The Angular app is set up as a static SPA with a `vercel.json` rewrite for client-side routing.
Before deploying, point the production API base URL to the backend you want to use. The local default is defined in `frontend/src/environments/environment.ts`.

## Possible future improvements

- Persist data with a database
- Add pagination for reservations
- Add a calendar view for bookings
- Add role-based access control
- Add export to CSV or PDF
