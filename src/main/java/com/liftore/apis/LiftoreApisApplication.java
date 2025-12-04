package com.liftore.apis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableScheduling
@EnableCaching
public class LiftoreApisApplication {
	public static void main(String[] args) {
		SpringApplication.run(LiftoreApisApplication.class, args);
	}
}
