package com.educationcrm_global;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class EducationcrmGlobalApplication {

	public static void main(String[] args) {
		SpringApplication.run(EducationcrmGlobalApplication.class, args);
	}

}
