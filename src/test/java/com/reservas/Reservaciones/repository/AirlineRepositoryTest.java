package com.reservas.Reservaciones.repository;

import com.reservas.Reservaciones.Entities.Airline;
import com.reservas.Reservaciones.Repository.AirlineRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AirlineRepository Integration Tests")
class AirlineRepositoryTest extends BaseRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AirlineRepository airlineRepository;

    // Variables para datos de prueba
    private Airline avianca;
    private Airline latam;

    @BeforeEach
    void setUp() {
        entityManager.clear();

        // Crear aerolíneas
        avianca = Airline.builder()
                .code("AV")
                .name("Avianca")
                .build();

        latam = Airline.builder()
                .code("LA")
                .name("LATAM Airlines")
                .build();

        entityManager.persistAndFlush(avianca);
        entityManager.persistAndFlush(latam);
    }

    @Test
    @DisplayName("Debe encontrar aerolínea por código")
    void shouldFindAirlineByCode() {
        // When
        Optional<Airline> result = airlineRepository.findByCode("AV");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Avianca");
        assertThat(result.get().getCode()).isEqualTo("AV");
    }

    @Test
    @DisplayName("Debe retornar empty cuando código no existe")
    void shouldReturnEmptyWhenCodeNotExists() {
        // When
        Optional<Airline> result = airlineRepository.findByCode("XX");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Debe ser case sensitive para el código")
    void shouldBeCaseSensitiveForCode() {
        // When
        Optional<Airline> result = airlineRepository.findByCode("av");

        // Then
        assertThat(result).isEmpty();
    }
}
