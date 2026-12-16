# KoFound — Intelligent Campus Lost & Found Platform

A Spring Boot 3 + PostgreSQL + Thymeleaf web app (Java 17, Maven) where
students report lost/found items, get automatic matches, and chat only once
a match exists. Role-based security (Student / Staff / Admin), email
verification, photo uploads and an admin dashboard.

## Run anywhere with Docker (recommended)

Requirements: Docker with the Compose plugin. Nothing else — no local JDK,
Maven or PostgreSQL needed.

```bash
cp .env.example .env   # then edit DB_PASSWORD and MAIL_* in .env
docker compose up --build
```

Then open <http://localhost:8082> (change `APP_PORT` in `.env` if 8082 is
busy). The database starts in a `postgres:16-alpine` container, waits for it
to be healthy, and the app is served with uploaded photos persisted in the
`uploads` volume and data in the `pgdata` volume.

Stop with `docker compose down` (add `-v` to wipe the database + uploads).

## Run locally without Docker

Requirements: JDK 17+ and a PostgreSQL database named `lostfound_db`
(default `jdbc:postgresql://localhost:5432/lostfound_db`, user `postgres`).

```bash
cp .env.example .env   # values are read by Spring from the environment
set -a; source .env; set +a
./mvnw spring-boot:run
```

All configuration (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `PORT`,
`MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`) is read from
environment variables — see `src/main/resources/application.properties`.
Uploaded photos live in `./uploads/` relative to the working directory.

## Test

```bash
./mvnw test   # requires a reachable PostgreSQL (app context loads the DB)
curl -I http://localhost:8082/login
```
