
package com.upi.disputeengine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DisputeEngineApplication {

    public static void main(String[] args) {
        SpringApplication.run(DisputeEngineApplication.class, args);
    }
}
