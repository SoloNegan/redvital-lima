package com.datamedica.redvital;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * RedVital Lima – API REST de DataMédica.
 * Organizada por bounded contexts (DDD): obras, evaluacion, alertas e iam.
 */
@SpringBootApplication
public class RedVitalApplication {
    public static void main(String[] args) {
        SpringApplication.run(RedVitalApplication.class, args);
    }
}
