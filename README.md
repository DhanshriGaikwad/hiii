# Spring Boot Booking System

This project implements a booking system with:
- JWT Authentication
- Role-Based Access Control (ADMIN/USER)
- Entities: User, Role, Resource, Reservation
- DTOs, Services, Controllers
- Filtering, Pagination, Sorting for reservations

## Default Users
- admin / admin123 (ROLE_ADMIN)
- user / user123 (ROLE_USER)

## How to Run
1. Update `application.properties` with your MySQL/Postgres credentials.
2. Run: `mvn spring-boot:run`
3. Test login: POST /auth/login with { "username": "admin", "password": "admin123" }

## Endpoints
## auth

POST /auth/login – Authenticate and get JWT

POST /auth/signup – Create new user

## Resources

GET /resources – Accessible by ADMIN & USER

POST /resources – ADMIN only

PUT /resources/{id} – ADMIN only

DELETE /resources/{id} – ADMIN only

## Reservations

GET /reservations – USER sees own, ADMIN sees all

POST /reservations – USER & ADMIN

PUT /reservations/{id} – ADMIN only

DELETE /reservations/{id} – ADMIN only
