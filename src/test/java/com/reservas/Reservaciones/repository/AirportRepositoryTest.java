package com.reservas.Reservaciones.repository;

import com.reservas.Reservaciones.Entities.Airport;
import com.reservas.Reservaciones.Repository.AirportRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AirportRepository Integration Tests")
class AirportRepositoryTest extends BaseRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AirportRepository airportRepository;

    private Airport bogota;
    private Airport madrid;

    @BeforeEach
    void setUp() {
        entityManager.clear();

        // Crear aeropuertos
        bogota = Airport.builder()
                .code("BOG")
                .name("El Dorado")
                .city("Bogotá")
                .build();

        madrid = Airport.builder()
                .code("MAD")
                .name("Barajas")
                .city("Madrid")
                .build();

        entityManager.persistAndFlush(bogota);
        entityManager.persistAndFlush(madrid);
    }

    @Test
    @DisplayName("Debe encontrar aeropuerto por código")
    void shouldFindAirportByCode() {
        // When
        Optional<Airport> result = airportRepository.findByCode("BOG");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("El Dorado");
        assertThat(result.get().getCity()).isEqualTo("Bogotá");
        assertThat(result.get().getCode()).isEqualTo("BOG");
    }

    @Test
    @DisplayName("Debe retornar empty cuando código no existe")
    void shouldReturnEmptyWhenCodeNotExists() {
        // When
        Optional<Airport> result = airportRepository.findByCode("XXX");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Debe ser case sensitive para el código")
    void shouldBeCaseSensitiveForCode() {
        // When
        Optional<Airport> result = airportRepository.findByCode("bog");

        // Then
        assertThat(result).isEmpty();
    }
}
