# Distributed Job Scheduler MVP

## Overview
A compact full-stack MVP for scheduling, executing, retrying, and observing distributed-style jobs using Spring Boot, React, MySQL, and Docker Compose.

## Features
- JWT authentication with register/login
- Projects and queues
- Job creation with immediate or delayed scheduling
- Background scheduler with claiming, concurrency limits, retries, heartbeats, logs, and DLQ
- React dashboard and queue/job inspection UI

## Tech stack
- Backend: Java 17, Spring Boot 3, Spring Web, Spring Data JPA, Spring Security, MySQL, JUnit 5
- Frontend: React, Vite, React Router, Axios, Chart.js
- Infrastructure: Docker Compose

## Folder structure
- backend/
- frontend/
- docs/
- docker-compose.yml

## Prerequisites
- JDK 17+
- Maven
- Node.js 18+
- Docker Desktop

## Environment variables
Backend uses defaults in application.yml and can be overridden with:
- DB_URL
- DB_USERNAME
- DB_PASSWORD
- JWT_SECRET
- JWT_EXPIRATION_MS
- WORKER_ID
- EXECUTOR_THREAD_POOL_SIZE

## Setup commands
```bash
cd backend
mvn test
mvn spring-boot:run
```

```bash
cd frontend
npm install
npm run dev
```

## Start MySQL
```bash
docker compose up -d database
```

## Run backend
```bash
cd backend
mvn spring-boot:run
```

## Run frontend
```bash
cd frontend
npm install
npm run dev
```

## Run tests
```bash
cd backend
mvn test
```

## Sample job payloads
- SLEEP: {"task":"SLEEP","durationMs":3000}
- COMPUTE: {"task":"COMPUTE","iterations":100000}
- FAIL: {"task":"FAIL","message":"Demo failure"}

## Demo walkthrough
1. Register/login.
2. Create a project and queue.
3. Create a SLEEP job and watch it move to completed.
4. Create a FAIL job and watch it retry until DLQ.
5. Inspect executions and logs.

## Known limitations
- The worker is embedded inside the backend for the MVP and should be extracted for production scale.
- The UI uses a simple local-only implementation for demonstration.
