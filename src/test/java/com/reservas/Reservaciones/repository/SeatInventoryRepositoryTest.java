package com.reservas.Reservaciones.repository;

import com.reservas.Reservaciones.Entities.*;
import com.reservas.Reservaciones.Repository.SeatInventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SeatInventoryRepository Integration Tests")
class SeatInventoryRepositoryTest extends BaseRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private SeatInventoryRepository seatInventoryRepository;

    private Flight flight1;
    private SeatInventory economyInventory;
    private SeatInventory businessInventory;

    @BeforeEach
    void setUp() {
        entityManager.clear();

        // Crear datos base
        Airline airline = Airline.builder()
                .code("AV")
                .name("Avianca")
                .build();
        entityManager.persistAndFlush(airline);

        Airport bogota = Airport.builder()
                .code("BOG")
                .name("El Dorado")
                .city("Bogotá")
                .build();

        Airport madrid = Airport.builder()
                .code("MAD")
                .name("Barajas")
                .city("Madrid")
                .build();

        entityManager.persistAndFlush(bogota);
        entityManager.persistAndFlush(madrid);

        // Crear vuelo
        flight1 = Flight.builder()
                .number("AV123")
                .airline(airline)
                .origin(bogota)
                .destination(madrid)
                .departureTime(OffsetDateTime.parse("2024-01-15T08:30:00Z"))
                .arrivalTime(OffsetDateTime.parse("2024-01-15T20:30:00Z"))
                .build();
        entityManager.persistAndFlush(flight1);

        // Crear inventarios de asientos
        economyInventory = SeatInventory.builder()
                .flight(flight1)
                .cabin(Cabin.ECONOMY)
                .totalSeats(180)
                .availableSeats(150)
                .build();

        businessInventory = SeatInventory.builder()
                .flight(flight1)
                .cabin(Cabin.BUSINESS)
                .totalSeats(20)
                .availableSeats(5)
                .build();

        entityManager.persistAndFlush(economyInventory);
        entityManager.persistAndFlush(businessInventory);
    }

    @Test
    @DisplayName("Debe encontrar inventario por vuelo y cabina")
    void shouldFindInventoryByFlightAndCabin() {
        // When
        Optional<SeatInventory> result = seatInventoryRepository.findByFlightIdAndCabin(
                flight1.getId(), Cabin.ECONOMY);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getTotalSeats()).isEqualTo(180);
        assertThat(result.get().getAvailableSeats()).isEqualTo(150);
        assertThat(result.get().getCabin()).isEqualTo(Cabin.ECONOMY);
    }

    @Test
    @DisplayName("Debe retornar empty para cabina inexistente")
    void shouldReturnEmptyForNonExistentCabin() {
        // When
        Optional<SeatInventory> result = seatInventoryRepository.findByFlightIdAndCabin(
                flight1.getId(), Cabin.PREMIUM);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Debe retornar empty para vuelo inexistente")
    void shouldReturnEmptyForNonExistentFlight() {
        // When
        Optional<SeatInventory> result = seatInventoryRepository.findByFlightIdAndCabin(
                999L, Cabin.ECONOMY);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Debe verificar que hay asientos mínimos disponibles - caso positivo")
    void shouldVerifyMinimumAvailableSeatsPositiveCase() {
        // When
        boolean hasMinimum = seatInventoryRepository.hasMinimumAvailableSeats(
                flight1.getId(), Cabin.ECONOMY, 100);

        // Then
        assertThat(hasMinimum).isTrue(); // 150 >= 100
    }

    @Test
    @DisplayName("Debe verificar que hay asientos mínimos disponibles - caso negativo")
    void shouldVerifyMinimumAvailableSeatsNegativeCase() {
        // When
        boolean hasMinimum = seatInventoryRepository.hasMinimumAvailableSeats(
                flight1.getId(), Cabin.BUSINESS, 10);

        // Then
        assertThat(hasMinimum).isFalse(); // 5 < 10
    }

    @Test
    @DisplayName("Debe verificar asientos mínimos exactos")
    void shouldVerifyExactMinimumAvailableSeats() {
        // When
        boolean hasMinimum = seatInventoryRepository.hasMinimumAvailableSeats(
                flight1.getId(), Cabin.BUSINESS, 5);

        // Then
        assertThat(hasMinimum).isTrue(); // 5 >= 5
    }

    @Test
    @DisplayName("Debe retornar false para vuelo inexistente al verificar asientos mínimos")
    void shouldReturnFalseForNonExistentFlightWhenCheckingMinimum() {
        // When
        boolean hasMinimum = seatInventoryRepository.hasMinimumAvailableSeats(
                999L, Cabin.ECONOMY, 1);

        // Then
        assertThat(hasMinimum).isFalse();
    }

    @Test
    @DisplayName("Debe retornar false para cabina inexistente al verificar asientos mínimos")
    void shouldReturnFalseForNonExistentCabinWhenCheckingMinimum() {
        // When
        boolean hasMinimum = seatInventoryRepository.hasMinimumAvailableSeats(
                flight1.getId(), Cabin.PREMIUM, 1);

        // Then
        assertThat(hasMinimum).isFalse();
    }
}

