package com.citizen.applicationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CitizenApplicationServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(CitizenApplicationServiceApplication.class, args);
	}

}
