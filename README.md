# Habit Pact: Backend

A Spring Boot REST API for Habit Pact, an app where two people share one habit streak.
The streak only grows on days when **both** check in, and it resets for both if either one misses a day.

[![CI](https://github.com/sanjay123-321/habit-pact-backend/actions/workflows/ci.yml/badge.svg)](https://github.com/sanjay123-321/habit-pact-backend/actions/workflows/ci.yml)

Android app: [habit-pact-android](https://github.com/sanjay123-321/habit-pact-android)

## Tech stack
Java 21, Spring Boot 4, Spring Data JPA, Spring Security with JWT, MySQL, JUnit 5, Mockito

## Endpoints
| Method | Path | Body | Sign-in needed |
|---|---|---|---|
| POST | `/auth/register` | `{ username, email, password }` | No |
| POST | `/auth/login` | `{ username, password }` | No |
| GET | `/pacts` | none | Yes |
| POST | `/pacts` | `{ partnerUsername, habitName }` | Yes |
| POST | `/pacts/{id}/checkin` | none | Yes |

Send the token as `Authorization: Bearer <token>`. Errors come back as `{ "message": "..." }`.

## How the streak works
- Each partner can check in once a day. A second try gets a 409.
- When the second partner checks in, the streak goes up by 1.
- If either partner's last check-in is older than yesterday, the streak is 0 for both.

## Run it
You need Java 21 and MySQL.

```
cp .env.example .env        # then fill in DB_PASSWORD and JWT_SECRET
set -a; source .env; set +a
./mvnw spring-boot:run
```

## Tests
```
./mvnw test
```
`contextLoads` starts the whole app, so MySQL has to be running and the variables above set.
