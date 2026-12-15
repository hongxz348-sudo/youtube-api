package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ApiCentralize {

	public static void main(String[] args) {
		SpringApplication.run(ApiCentralize.class, args);
		System.out.print("Server running on PORT: http://localhsot:8080");
	}

}
