package com.example.emailreplieragent;

import org.springframework.boot.test.context.TestConfiguration;

/**
 * Shared Testcontainers configuration for integration tests and local test runs.
 * Add {@code @Bean} container definitions (optionally with {@code @ServiceConnection})
 * here as external dependencies (e.g. database, LLM/mock server, mail server) are introduced.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

}
