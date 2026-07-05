package com.example.jobscheduler.service;

import com.example.jobscheduler.domain.Worker;
import com.example.jobscheduler.domain.WorkerStatus;
import com.example.jobscheduler.repository.WorkerRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class WorkerService {
    private final WorkerRepository workerRepository;
    private final String workerId;

    public WorkerService(WorkerRepository workerRepository, @Value("${app.scheduler.worker-id}") String workerId) {
        this.workerRepository = workerRepository;
        this.workerId = workerId;
    }

    @Transactional
    public Worker registerOrGetWorker() {
        return workerRepository.findByWorkerId(workerId).orElseGet(() -> {
            Worker worker = new Worker();
            worker.setWorkerId(workerId + "-" + UUID.randomUUID().toString().substring(0, 8));
            worker.setStatus(WorkerStatus.ONLINE);
            return workerRepository.save(worker);
        });
    }

    @Transactional
    public Worker heartbeat(Worker worker, WorkerStatus status) {
        worker.setLastHeartbeatAt(Instant.now());
        worker.setStatus(status);
        return workerRepository.save(worker);
    }

    public List<Worker> listWorkers() {
        return workerRepository.findAll();
    }

    @Transactional
    public void markOffline(Worker worker) {
        worker.setStatus(WorkerStatus.OFFLINE);
        workerRepository.save(worker);
    }
}
