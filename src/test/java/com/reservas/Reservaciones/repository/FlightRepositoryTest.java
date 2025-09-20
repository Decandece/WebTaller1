package com.reservas.Reservaciones.repository;

import com.reservas.Reservaciones.Entities.*;
import com.reservas.Reservaciones.Repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("FlightRepository Integration Tests")
class FlightRepositoryTest extends BaseRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private FlightRepository flightRepository;

    private Airline avianca;
    private Airport bogota;
    private Airport madrid;
    private Flight flight1;
    private Flight flight2;
    private Tag promoTag;
    private Tag ecoTag;

    @BeforeEach
    void setUp() {
        entityManager.clear();

        // Crear aerolínea
        avianca = Airline.builder()
                .code("AV")
                .name("Avianca")
                .build();
        entityManager.persistAndFlush(avianca);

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

        // Crear tags
        promoTag = Tag.builder()
                .name("promo")
                .build();

        ecoTag = Tag.builder()
                .name("eco")
                .build();

        entityManager.persistAndFlush(promoTag);
        entityManager.persistAndFlush(ecoTag);

        // Crear vuelos
        flight1 = Flight.builder()
                .number("AV123")
                .airline(avianca)
                .origin(bogota)
                .destination(madrid)
                .departureTime(OffsetDateTime.parse("2024-01-15T08:30:00Z"))
                .arrivalTime(OffsetDateTime.parse("2024-01-15T20:30:00Z"))
                .build();

        flight2 = Flight.builder()
                .number("AV456")
                .airline(avianca)
                .origin(madrid)
                .destination(bogota)
                .departureTime(OffsetDateTime.parse("2024-01-16T10:00:00Z"))
                .arrivalTime(OffsetDateTime.parse("2024-01-16T22:00:00Z"))
                .build();

        entityManager.persistAndFlush(flight1);
        entityManager.persistAndFlush(flight2);
    }

    @Test
    @DisplayName("Debe encontrar vuelos por nombre de aerolínea con paginación")
    void shouldFindFlightsByAirlineName() {
        // Given
        PageRequest pageRequest = PageRequest.of(0, 10);

        // When
        Page<Flight> result = flightRepository.findByAirlineName("Avianca", pageRequest);

        // Then
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent())
                .extracting(Flight::getNumber)
                .containsExactlyInAnyOrder("AV123", "AV456");
    }

    @Test
    @DisplayName("Debe retornar página vacía para aerolínea inexistente")
    void shouldReturnEmptyPageForNonExistentAirline() {
        // Given
        PageRequest pageRequest = PageRequest.of(0, 10);

        // When
        Page<Flight> result = flightRepository.findByAirlineName("NoExiste", pageRequest);

        // Then
        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }

    @Test
    @DisplayName("Debe encontrar vuelos por origen, destino y ventana de tiempo")
    void shouldFindFlightsByOriginDestinationAndTimeWindow() {
        // Given
        OffsetDateTime from = OffsetDateTime.parse("2024-01-15T00:00:00Z");
        OffsetDateTime to = OffsetDateTime.parse("2024-01-15T23:59:59Z");
        PageRequest pageRequest = PageRequest.of(0, 10);

        // When
        Page<Flight> result = flightRepository.findByOriginCodeAndDestinationCodeAndDepartureTimeBetween(
                "BOG", "MAD", from, to, pageRequest);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getNumber()).isEqualTo("AV123");
        assertThat(result.getContent().get(0).getOrigin().getCode()).isEqualTo("BOG");
        assertThat(result.getContent().get(0).getDestination().getCode()).isEqualTo("MAD");
    }

    @Test
    @DisplayName("Debe retornar lista vacía cuando no hay vuelos en el rango de tiempo")
    void shouldReturnEmptyWhenNoFlightsInTimeRange() {
        // Given
        OffsetDateTime from = OffsetDateTime.parse("2024-01-20T00:00:00Z");
        OffsetDateTime to = OffsetDateTime.parse("2024-01-20T23:59:59Z");
        PageRequest pageRequest = PageRequest.of(0, 10);

        // When
        Page<Flight> result = flightRepository.findByOriginCodeAndDestinationCodeAndDepartureTimeBetween(
                "BOG", "MAD", from, to, pageRequest);

        // Then
        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }

    @Test
    @DisplayName("Debe encontrar vuelos con filtros opcionales")
    void shouldFindFlightsWithOptionalFilters() {
        // Given
        OffsetDateTime from = OffsetDateTime.parse("2024-01-15T00:00:00Z");
        OffsetDateTime to = OffsetDateTime.parse("2024-01-17T23:59:59Z");

        // When - Solo origen especificado
        List<Flight> fromBogota = flightRepository.findFlightsWithAllAssociations(
                "BOG", null, from, to);

        // Then
        assertThat(fromBogota).hasSize(1);
        assertThat(fromBogota.get(0).getNumber()).isEqualTo("AV123");

        // When - Solo destino especificado
        List<Flight> toBogota = flightRepository.findFlightsWithAllAssociations(
                null, "BOG", from, to);

        // Then
        assertThat(toBogota).hasSize(1);
        assertThat(toBogota.get(0).getNumber()).isEqualTo("AV456");

        // When - Sin filtros de aeropuerto
        List<Flight> allFlights = flightRepository.findFlightsWithAllAssociations(
                null, null, from, to);

        // Then
        assertThat(allFlights).hasSize(2);
    }

    @Test
    @DisplayName("Debe encontrar vuelos que tienen TODAS las tags especificadas")
    void shouldFindFlightsWithAllTags() {
        // Given - Agregar tags a flight1
        flight1.addTag(promoTag);
        flight1.addTag(ecoTag);
        entityManager.persistAndFlush(flight1);

        // flight2 solo tiene una tag
        flight2.addTag(promoTag);
        entityManager.persistAndFlush(flight2);

        List<String> requiredTags = List.of("promo", "eco");

        // When
        List<Flight> result = flightRepository.findFlightsWithAllTags(
                requiredTags, requiredTags.size());

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getNumber()).isEqualTo("AV123");
    }

    @Test
    @DisplayName("Debe retornar lista vacía cuando no hay vuelos con todas las tags")
    void shouldReturnEmptyWhenNoFlightsHaveAllTags() {
        // Given - Solo agregar una tag a cada vuelo
        flight1.addTag(promoTag);
        flight2.addTag(ecoTag);
        entityManager.persistAndFlush(flight1);
        entityManager.persistAndFlush(flight2);

        List<String> requiredTags = List.of("promo", "eco");

        // When
        List<Flight> result = flightRepository.findFlightsWithAllTags(
                requiredTags, requiredTags.size());

        // Then
        assertThat(result).isEmpty();
    }
}

