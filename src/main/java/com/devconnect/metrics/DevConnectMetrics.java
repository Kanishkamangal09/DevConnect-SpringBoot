package com.devconnect.metrics;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

/**
 * DevConnectMetrics keeps a running count of API calls.
 *
 * @Component makes Spring create ONE shared instance (a singleton bean),
 * so every class that injects it sees the same counter.
 * AtomicLong keeps the count correct when many requests arrive at once.
 * The count resets when the app restarts.
 */
@Component
public class DevConnectMetrics {

    private final AtomicLong totalApiCalls = new AtomicLong(0);

    /** Adds 1 to the counter. */
    public void increment() {
        totalApiCalls.incrementAndGet();
    }

    /** Returns the current count. */
    public long getTotalApiCalls() {
        return totalApiCalls.get();
    }
}
