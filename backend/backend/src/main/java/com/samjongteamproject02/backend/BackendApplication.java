package com.samjongteamproject02.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BackendApplication {

	// DB 킬 때 명령어 : docker compose up -d
	// swagger 주소 : http://localhost:8080/swagger-ui.html
	// Adminer 주소 : http://localhost:8081/
	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}
	
}
