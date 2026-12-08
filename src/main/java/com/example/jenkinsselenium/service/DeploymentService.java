package com.example.jenkinsselenium.service;

import com.example.jenkinsselenium.model.DeploymentRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class DeploymentService {

    private final String serviceName;
    private final String defaultVersion;
    private final String defaultEnvironment;
    private final Instant startedAt = Instant.now();
    private final List<DeploymentRecord> history = new CopyOnWriteArrayList<>();

    public DeploymentService(
            @Value("${spring.application.name:jenkinsselenium}") String serviceName,
            @Value("${app.version:1.0-SNAPSHOT}") String defaultVersion,
            @Value("${app.environment:ec2-prod}") String defaultEnvironment) {
        this.serviceName = serviceName;
        this.defaultVersion = defaultVersion;
        this.defaultEnvironment = defaultEnvironment;
        history.add(new DeploymentRecord(
                "boot-initial",
                this.serviceName,
                this.defaultVersion,
                this.defaultEnvironment,
                "ACTIVE",
                this.startedAt
        ));
    }

    public String getServiceName() {
        return serviceName;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public List<DeploymentRecord> listDeployments() {
        return List.copyOf(history);
    }

    public DeploymentRecord recordDeployment(String version, String environment, String status) {
        String resolvedVersion = (version == null || version.isBlank()) ? defaultVersion : version.trim();
        String resolvedEnv = (environment == null || environment.isBlank()) ? defaultEnvironment : environment.trim();
        String resolvedStatus = (status == null || status.isBlank()) ? "DEPLOYED" : status.trim().toUpperCase();

        DeploymentRecord record = new DeploymentRecord(
                UUID.randomUUID().toString().substring(0, 8),
                serviceName,
                resolvedVersion,
                resolvedEnv,
                resolvedStatus,
                Instant.now()
        );
        history.add(record);
        return record;
    }
}
