package com.devconnect.controller;

import com.devconnect.metrics.DevConnectMetrics;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * MetricsController exposes the API-call counter (TICKET-009).
 */
@RestController
@RequestMapping("/api/v1/metrics")
public class MetricsController {

    // Same shared DevConnectMetrics instance that DeveloperServiceImpl increments
    private final DevConnectMetrics metrics;

    public MetricsController(DevConnectMetrics metrics) {
        this.metrics = metrics;
    }

    /**
     * GET /api/v1/metrics
     * Response: 200 OK + {"totalApiCalls": <count>}
     */
    @GetMapping
    public ResponseEntity<Map<String, Long>> getMetrics() {
        return ResponseEntity.ok(Map.of("totalApiCalls", metrics.getTotalApiCalls()));
    }
}
