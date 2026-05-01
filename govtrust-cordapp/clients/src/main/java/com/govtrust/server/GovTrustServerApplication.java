package com.govtrust.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * GovTrust Spring Boot Server — The Middleware Bridge.
 * Connects React frontend and Python AI orchestrator to the Corda DLT.
 */
@SpringBootApplication
public class GovTrustServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(GovTrustServerApplication.class, args);
    }
}
