package com.Thusia.RestAPI;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RestApiApplication {
	//TODO: use SLF4J for logger.
	//TODO: Add a boolean to turn on and off logging, verbose
	public static void main(String[] args) {
		SpringApplication.run(RestApiApplication.class, args);
	}

}
