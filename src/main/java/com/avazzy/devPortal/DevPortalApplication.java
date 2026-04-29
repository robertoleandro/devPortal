package com.avazzy.devPortal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DevPortalApplication {

	public static void main(String[] args) {
		SpringApplication.run(DevPortalApplication.class, args);
	}

}
