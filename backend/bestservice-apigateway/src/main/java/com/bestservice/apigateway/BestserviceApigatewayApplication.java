package com.bestservice.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BestserviceApigatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(BestserviceApigatewayApplication.class, args);
		System.out.println("Api gateway service started");
	}

}
