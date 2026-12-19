# Car Rental System

Full-stack car rental platform where customers browse cars by city, check availability for their dates, book and pay, and admins manage the fleet and view revenue insights.

## Features

- **Customer dashboard:** city selector, car listings per location, and a date-range availability check with validation before booking.
- **Booking and payments:** rental creation with automatic rental-period calculation, and a payment flow.
- **Rental history:** a customer view of past rentals with loading, error and empty states.
- **Admin dashboard:** insert, update, view and delete records across six collections (cars, customers, locations, maintenance records, payments, rentals).
- **Admin insights:** reports for top revenue cars, revenue vs. maintenance cost, revenue by model, and top customers by city, filtered by city, date range and model.

## Tech stack

| Layer | Technology |
| --- | --- |
| Frontend | React, React Router, Axios, CSS |
| Backend | Spring Boot, Spring Data MongoDB, REST APIs |
| Database | MongoDB |

## Project structure

- `car-rental-ui/` - React frontend
- `backend/` - Spring Boot REST API

## Run locally

1. Start MongoDB on `localhost:27017`
2. Backend: `cd backend && ./mvnw spring-boot:run` (port 8080)
3. Frontend: `cd car-rental-ui && npm install && npm start`
4. Open http://localhost:3000

## Known limitations and next steps

- Passwords are stored in plain text and login returns a message instead of a token. Planned: Spring Security with hashed passwords and JWT.
- API URLs are hardcoded to `localhost:8080`. Planned: environment-based configuration.
- No automated tests beyond the defaults. Planned: React Testing Library and JUnit tests.
