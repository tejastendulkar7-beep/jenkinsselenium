package com.example.jenkinsselenium.model;

import java.time.Instant;

public record DeploymentRecord(
        String id,
        String serviceName,
        String version,
        String environment,
        String status,
        Instant deployedAt
) {}
