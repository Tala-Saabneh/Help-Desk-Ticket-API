package com.example.help_desk_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class HelpDeskApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(HelpDeskApiApplication.class, args);
	}

}
