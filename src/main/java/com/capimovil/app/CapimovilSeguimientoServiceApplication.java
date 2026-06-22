package com.capimovil.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@EnableMethodSecurity
@ConfigurationPropertiesScan
@SpringBootApplication
public class CapimovilSeguimientoServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CapimovilSeguimientoServiceApplication.class, args);
    }
}
