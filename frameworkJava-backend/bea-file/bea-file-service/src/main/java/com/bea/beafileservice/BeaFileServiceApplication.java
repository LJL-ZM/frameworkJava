package com.bea.beafileservice;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication
public class BeaFileServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BeaFileServiceApplication.class, args);
    }
}
