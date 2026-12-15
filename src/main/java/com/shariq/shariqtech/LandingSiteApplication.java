package com.shariq.shariqtech;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LandingSiteApplication {

    public static void main(String[] args) {
        SpringApplication.run(LandingSiteApplication.class, args);
    }

}
