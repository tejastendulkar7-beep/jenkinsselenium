package com.example.jenkinsselenium.model;

import java.time.Instant;

public class DeploymentRecord {

    private final String id;
    private final String serviceName;
    private final String version;
    private final String environment;
    private final String status;
    private final Instant deployedAt;

    public DeploymentRecord(
            String id,
            String serviceName,
            String version,
            String environment,
            String status,
            Instant deployedAt) {
        this.id = id;
        this.serviceName = serviceName;
        this.version = version;
        this.environment = environment;
        this.status = status;
        this.deployedAt = deployedAt;
    }

    public String getId() {
        return id;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getVersion() {
        return version;
    }

    public String getEnvironment() {
        return environment;
    }

    public String getStatus() {
        return status;
    }

    public Instant getDeployedAt() {
        return deployedAt;
    }
}
