# Design Decisions

## Embedded worker for the MVP
The scheduler runs inside the Spring Boot backend so the MVP stays small and runnable without introducing separate infrastructure.

## Production split
In production, the worker loop could be moved into standalone worker instances that consume the same database and scale horizontally.

## Atomic claim strategy
The MVP uses a MySQL-friendly native query with SKIP LOCKED to claim a single eligible job safely within a transaction.

## Concurrency limit strategy
Queues track active claimed/running jobs and refuse new claims once the limit is reached.

## Retry strategy
The retry policy supports fixed and exponential delays, capped by max delay.

## DLQ behavior
Jobs that exhaust retries are moved to the DLQ and can be retried manually.

## Trade-offs
The approach favors simplicity and clarity over full distributed guarantees, which is appropriate for an MVP.
