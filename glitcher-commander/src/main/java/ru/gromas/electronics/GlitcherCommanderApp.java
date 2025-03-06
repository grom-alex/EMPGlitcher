package ru.gromas.electronics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class GlitcherCommanderApp
{
    public static void main(String[] args) {
        SpringApplication.run(GlitcherCommanderApp.class, args);
    }
}
