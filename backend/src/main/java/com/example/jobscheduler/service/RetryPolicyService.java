package com.example.jobscheduler.service;

import com.example.jobscheduler.domain.RetryPolicy;
import com.example.jobscheduler.domain.RetryStrategy;
import org.springframework.stereotype.Service;

@Service
public class RetryPolicyService {
    public int calculateDelay(RetryPolicy policy, int retryCount) {
        if (policy == null) {
            return 0;
        }
        if (policy.getStrategy() == RetryStrategy.EXPONENTIAL) {
            int delay = policy.getBaseDelaySeconds() * (1 << Math.max(0, retryCount - 1));
            return Math.min(delay, policy.getMaxDelaySeconds());
        }
        return Math.min(policy.getBaseDelaySeconds(), policy.getMaxDelaySeconds());
    }
}
