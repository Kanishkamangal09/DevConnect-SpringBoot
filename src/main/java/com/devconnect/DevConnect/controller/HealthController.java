package com.devconnect.DevConnect.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Liveness endpoints, handy for confirming the application started before exercising the API.
 */
@RestController
public class HealthController {

    @GetMapping("/health")
    public String health() {
        return "DevConnect backend is LIVE and HEALTHY!";
    }

    /** Jackson turns the returned map into the JSON body; LinkedHashMap keeps the key order. */
    @GetMapping("/api/v1/status")
    public Map<String, Object> status() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("service", "DevConnect");
        status.put("status", "Running");
        status.put("version", "1.0.0");
        status.put("timestamp", LocalDateTime.now().toString());
        return status;
    }
}
