package com.pharmacy.config;

import com.vaadin.flow.spring.annotation.EnableVaadin;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableVaadin("com.pharmacy.views")
public class VaadinConfig {
    // Vaadin auto-configuration is handled by spring boot starter
    // This class ensures Vaadin scans the correct package
}
