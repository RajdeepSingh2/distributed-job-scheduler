# Database Design

```mermaid
erDiagram
  USER ||--o{ PROJECT : owns
  PROJECT ||--o{ JOB_QUEUE : contains
  JOB_QUEUE ||--o{ JOB : contains
  JOB_QUEUE ||--|| RETRY_POLICY : uses
  JOB ||--o{ JOB_EXECUTION : runs
  WORKER ||--o{ JOB_EXECUTION : executes
  JOB ||--o{ JOB_LOG : emits
  JOB ||--o| DEAD_LETTER_ENTRY : may_be_in
```

## Notes
- Primary keys use Long IDs.
- FKs link users, projects, queues, jobs, workers, and DLQ entries.
- Indexes exist for job status, queue/status, scheduledAt, and nextRetryAt.
- The schema uses simple cascading rules so the MVP remains understandable and easy to operate.
- For larger scale, the job table should be partitioned and the scheduler extracted into separate worker services.
