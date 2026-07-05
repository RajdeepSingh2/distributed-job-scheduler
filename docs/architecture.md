# Architecture

```mermaid
flowchart LR
  React[React Dashboard] --> API[Spring Boot REST API]
  API --> DB[(MySQL)]
  API --> Scheduler[Scheduler]
  Scheduler --> Claim[Claim Service]
  Scheduler --> Executor[Executor Worker Pool]
  Scheduler --> Retry[Retry Processor]
```

The backend exposes REST endpoints for authentication, projects, queues, jobs, workers, and DLQ. The scheduler polls due jobs, claims them safely, executes them concurrently, records executions/logs, and handles retries and DLQ transitions.
