package com.example.retry.simulator;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;

import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
public class FailureSimulator {

    private final AtomicInteger remainingFailures = new AtomicInteger(2);

    public void simulateIfNeeded() {
        int remaining = remainingFailures.getAndDecrement();
        if (remaining > 0) {
            log.warn("Simulating failure — {} failure(s) still queued after this one", remaining - 1);
            throw new ResourceAccessException("Simulated network failure");
        }
    }

    public void reset(int count) {
        remainingFailures.set(count);
        log.info("FailureSimulator reset — will fail next {} attempt(s)", count);
    }
}
