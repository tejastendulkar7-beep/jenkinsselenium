package com.example.jenkinsselenium.controller;

import com.example.jenkinsselenium.model.DeploymentRecord;
import com.example.jenkinsselenium.service.DeploymentService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DeploymentController {

    private final DeploymentService deploymentService;

    public DeploymentController(DeploymentService deploymentService) {
        this.deploymentService = deploymentService;
    }

    @GetMapping("/status")
    public Map<String, Object> status() {
        return Map.of(
            "service", deploymentService.getServiceName(),
            "status", "UP",
            "startedAt", deploymentService.getStartedAt().toString(),
            "totalRecords", deploymentService.listDeployments().size()
        );
    }

    @GetMapping("/deployments")
    public List<DeploymentRecord> deployments() {
        return deploymentService.listDeployments();
    }

    @PostMapping("/deployments")
    public ResponseEntity<DeploymentRecord> createDeployment(
            @RequestBody Map<String, String> payload) {

        DeploymentRecord created = deploymentService.recordDeployment(
            payload.get("version"),
            payload.get("environment"),
            payload.get("status")
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // Intentional SonarCloud code smell for testing
    @GetMapping("/test-sonar")
    public String testSonar() {

        String password = "admin123";

        System.out.println("Testing SonarCloud");

        return password;
    }
}