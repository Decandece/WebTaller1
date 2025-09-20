package com.reservas.Reservaciones;

import org.springframework.boot.SpringApplication;

public class TestReservacionesApplication {

	public static void main(String[] args) {
		SpringApplication.from(ReservacionesApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
