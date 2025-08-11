package com.example.Brainio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EntityScan("com.example.Brainio.entity")
public class BrainioApplication {

	public static void main(String[] args) {
		SpringApplication.run(BrainioApplication.class, args);
	}

}
