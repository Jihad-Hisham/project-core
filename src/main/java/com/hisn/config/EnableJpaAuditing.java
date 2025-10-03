package com.hisn.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * JPA Auditing Configuration - إعدادات تدقيق JPA
 * 
 * This configuration enables JPA auditing for automatic
 * timestamp management on entities.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Configuration
@EnableJpaAuditing
public class EnableJpaAuditing {
    // This class enables JPA auditing functionality
}
