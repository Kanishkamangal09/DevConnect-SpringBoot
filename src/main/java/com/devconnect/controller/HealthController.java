package com.devconnect.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * HealthController provides a simple endpoint to verify the backend is running.
 * This is the first endpoint in DevConnect.
 */
@RestController   // ← Marks this class as a REST API controller
                  //   (combines @Controller + @ResponseBody)
public class HealthController {

    /**
     * GET /health
     * Returns a simple status message.
     */
    @GetMapping("/health")
    public String health() {
        return "DevConnect backend is live!";
    }

    /**
     * GET /api/v1/status
     * Returns structured status information as JSON.
     */
    @GetMapping("/api/v1/status")
    public Map<String, Object> status() {
        Map<String, Object> status = new HashMap<>();
        status.put("service", "devconnect");
        status.put("status", "running");
        status.put("version", "1.0.0");
        status.put("timestamp", LocalDateTime.now().toString());
        return status;
    }
}