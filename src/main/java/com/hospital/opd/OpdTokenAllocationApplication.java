package com.hospital.opd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class OpdTokenAllocationApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpdTokenAllocationApplication.class, args);
    }
}



