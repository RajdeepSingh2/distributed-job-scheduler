package com.example.jobscheduler;

import com.example.jobscheduler.domain.RetryPolicy;
import com.example.jobscheduler.domain.RetryStrategy;
import com.example.jobscheduler.service.RetryPolicyService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RetryPolicyServiceTest {

    private final RetryPolicyService retryPolicyService = new RetryPolicyService();

    @Test
    void fixedRetryUsesBaseDelay() {
        RetryPolicy policy = new RetryPolicy();
        policy.setStrategy(RetryStrategy.FIXED);
        policy.setBaseDelaySeconds(10);
        policy.setMaxDelaySeconds(60);
        policy.setMaxRetries(3);

        assertEquals(10, retryPolicyService.calculateDelay(policy, 1));
    }

    @Test
    void exponentialRetryCapsAtMaxDelay() {
        RetryPolicy policy = new RetryPolicy();
        policy.setStrategy(RetryStrategy.EXPONENTIAL);
        policy.setBaseDelaySeconds(5);
        policy.setMaxDelaySeconds(12);
        policy.setMaxRetries(5);

        assertEquals(12, retryPolicyService.calculateDelay(policy, 4));
    }

    @Test
    void exponentialRetryUsesExponentialBackoff() {
        RetryPolicy policy = new RetryPolicy();
        policy.setStrategy(RetryStrategy.EXPONENTIAL);
        policy.setBaseDelaySeconds(3);
        policy.setMaxDelaySeconds(100);
        policy.setMaxRetries(5);

        assertEquals(24, retryPolicyService.calculateDelay(policy, 4));
    }
}
