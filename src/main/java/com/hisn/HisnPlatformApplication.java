package com.hisn;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main Application Class for Hisn Platform
 * منصة حصن - نظام حجز المختصين
 * 
 * This application provides a complete backend solution for expert booking platform
 * including user management, booking system, payment processing, and Zoom integration.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class HisnPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(HisnPlatformApplication.class, args);
    }
}
