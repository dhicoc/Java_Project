package com.example.backend.controller;

import com.example.backend.utils.ResponseUtil;
import com.example.backend.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
@Tag(name = "Health Check", description = "Health check APIs")
public class HealthController {

    @GetMapping
    @Operation(summary = "Health check endpoint")
    public Result<Map<String, String>> health() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "UP");
        status.put("application", "Backend Application");
        return ResponseUtil.success(status);
    }
}
