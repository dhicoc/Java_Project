package com.example.demo.controller;

import com.example.demo.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/public/health")
@Tag(name = "Public APIs", description = "Publicly accessible endpoints")
public class HealthController {

    @GetMapping
    @Operation(summary = "Health check", description = "Check if the application is running")
    public ApiResponse<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now());
        health.put("application", "Infrastructure Utilities Demo");
        return ApiResponse.success(health);
    }

    @GetMapping("/detailed")
    @Operation(summary = "Detailed health check", description = "Detailed health information")
    public ApiResponse<Map<String, Object>> detailedHealthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now());
        health.put("application", "Infrastructure Utilities Demo");
        health.put("version", "1.0.0");
        health.put("features", new String[]{"Global Exception Handler", "API Response Wrapper", "Swagger UI", "Logging"});
        return ApiResponse.success(health);
    }
}