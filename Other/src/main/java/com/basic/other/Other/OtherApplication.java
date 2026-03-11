package com.basic.other.Other;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication(scanBasePackages = {
//		"com.cms.a_service",
		"com.basic.other.Other",
		"com.cms.rabbitmq_common_service"
})
public class OtherApplication {

	public static void main(String[] args) {
		SpringApplication.run(OtherApplication.class, args);
	}

}
