# API Documentation

## Authentication
- POST /api/auth/register
- POST /api/auth/login

## Projects
- POST /api/projects
- GET /api/projects
- GET /api/projects/{id}

## Queues
- POST /api/projects/{projectId}/queues
- GET /api/projects/{projectId}/queues
- GET /api/queues/{queueId}
- POST /api/queues/{queueId}/pause
- POST /api/queues/{queueId}/resume
- GET /api/queues/{queueId}/stats

## Jobs
- POST /api/queues/{queueId}/jobs
- GET /api/queues/{queueId}/jobs
- GET /api/jobs/{jobId}
- GET /api/jobs/{jobId}/executions
- GET /api/jobs/{jobId}/logs
- POST /api/jobs/{jobId}/retry

## DLQ
- GET /api/queues/{queueId}/dlq
- POST /api/dlq/{entryId}/retry

## Dashboard and workers
- GET /api/dashboard/summary
- GET /api/dashboard/status-distribution
- GET /api/workers
