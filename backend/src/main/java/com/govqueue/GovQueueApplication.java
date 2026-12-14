package com.govqueue;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Entry Point for the Government Office Queue Management System.
 *
 * Annotations:
 * - @SpringBootApplication: Combines @Configuration, @EnableAutoConfiguration,
 *   and @ComponentScan into one convenient annotation.
 */
@SpringBootApplication
public class GovQueueApplication {

    public static void main(String[] args) {
        SpringApplication.run(GovQueueApplication.class, args);
        System.out.println("===============================================================");
        System.out.println(" GovQueue Spring Boot Backend is RUNNING on http://localhost:8080");
        System.out.println(" Public APIs:   http://localhost:8080/api/offices");
        System.out.println(" Admin APIs:    http://localhost:8080/api/admin/stats");
        System.out.println(" Staff APIs:    http://localhost:8080/api/staff/desk/desk-1");
        System.out.println("===============================================================");
    }
}
