package com.lifelink.health;

import com.lifelink.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "Health & System", description = "System diagnostic and liveness probes")
public class HealthController {

    @Value("${spring.application.name:lifelink-backend}")
    private String applicationName;

    @GetMapping
    @Operation(summary = "System Health Check", description = "Returns the real-time operational status of the service.")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getHealth() {
        Map<String, Object> healthData = new HashMap<>();
        healthData.put("status", "UP");
        healthData.put("service", applicationName);
        healthData.put("version", "1.0.0");
        healthData.put("timestamp", Instant.now().toString());
        healthData.put("uptimeMillis", ManagementFactory.getRuntimeMXBean().getUptime());
        healthData.put("javaVersion", System.getProperty("java.version"));

        return ResponseEntity.ok(ApiResponse.success("LifeLink service is operational", healthData));
    }
}
