package com.turbine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Turbine Application Entry Point
 *
 * This is the main Spring Boot application class that bootstraps the entire application.
 * It scans all sub-modules (common, repository, service) for components.
 */
@SpringBootApplication
public class TurbineApplication {

    public static void main(String[] args) {
        SpringApplication.run(TurbineApplication.class, args);
        System.out.println("========================================");
        System.out.println("Turbine Application Started Successfully!");
        System.out.println("========================================");
    }
}
