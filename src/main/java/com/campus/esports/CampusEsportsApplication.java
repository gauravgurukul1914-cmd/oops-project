package com.campus.esports;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Campus Esports Tournament Management System Spring Boot application.
 */
@SpringBootApplication
public class CampusEsportsApplication {

    /**
     * Launches the Spring Boot application server on the configured port.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(CampusEsportsApplication.class, args);
    }
}
