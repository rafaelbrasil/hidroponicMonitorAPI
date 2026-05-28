package com.hydroponic.monitor.controller;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Lightweight healthcheck endpoint — used by uptime monitors (e.g. UptimeRobot)
 * to keep the Render free-tier service warm and avoid cold-start auth failures.
 *
 * Disabled by default. To enable, set in application.properties (or env var):
 *   app.health.enabled=true
 *
 * Accessible without authentication at: GET /api/health
 */
@ConditionalOnProperty(name = "app.health.enabled", havingValue = "true", matchIfMissing = false)
@RestController
@RequestMapping("/api/health")
public class HealthController {

    @GetMapping
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}


