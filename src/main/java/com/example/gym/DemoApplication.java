package com.example.gym;

import com.example.gym.service.SeedDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@Slf4j
@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

	@Bean
	CommandLineRunner poblarData(SeedDataService seedDataService) {
		return args -> {
			int usuarios = seedDataService.poblarUsuarios();
			int planes = seedDataService.poblarPlanes();
			int suscripciones = seedDataService.poblarSuscripciones();
			int actividades = seedDataService.poblarActividades();
			int salas = seedDataService.poblarSalas();
			int instructores = seedDataService.poblarInstructores();
			int clases = seedDataService.poblarClases();
			log.info("Seed data: {} usuarios, {} planes, {} suscripciones, {} actividades, {} salas, {} instructores, {} clases.",
					usuarios, planes, suscripciones, actividades, salas, instructores, clases);
		};
	}
}
