package com.cms.b_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

//@SpringBootApplication


@SpringBootApplication(scanBasePackages = {
		"com.cms.b_service",
		"com.cms.rabbitmq_common_service"
})

public class BServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(BServiceApplication.class, args);
	}

}
