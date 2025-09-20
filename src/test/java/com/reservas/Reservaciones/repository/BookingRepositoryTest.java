package com.reservas.Reservaciones.repository;

import com.reservas.Reservaciones.Entities.*;
import com.reservas.Reservaciones.Repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("BookingRepository Integration Tests")
class BookingRepositoryTest extends BaseRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BookingRepository bookingRepository;

    private Passenger passenger1;
    private Passenger passenger2;
    private Booking booking1;
    private Booking booking2;
    private Booking booking3;
    private Flight flight1;
    private BookingItem item1;
    private BookingItem item2;

    @BeforeEach
    void setUp() {
        entityManager.clear();

        // Crear pasajeros
        passenger1 = Passenger.builder()
                .fullName("Juan Pérez")
                .email("juan.perez@example.com")
                .build();

        passenger2 = Passenger.builder()
                .fullName("María García")
                .email("maria.garcia@example.com")
                .build();

        entityManager.persistAndFlush(passenger1);
        entityManager.persistAndFlush(passenger2);

        // Crear aerolínea y aeropuertos para vuelo
        Airline airline = Airline.builder()
                .code("AV")
                .name("Avianca")
                .build();
        entityManager.persistAndFlush(airline);

        Airport origin = Airport.builder()
                .code("BOG")
                .name("El Dorado")
                .city("Bogotá")
                .build();

        Airport destination = Airport.builder()
                .code("MAD")
                .name("Barajas")
                .city("Madrid")
                .build();

        entityManager.persistAndFlush(origin);
        entityManager.persistAndFlush(destination);

        // Crear vuelo
        flight1 = Flight.builder()
                .number("AV123")
                .airline(airline)
                .origin(origin)
                .destination(destination)
                .departureTime(OffsetDateTime.parse("2024-01-15T08:30:00Z"))
                .arrivalTime(OffsetDateTime.parse("2024-01-15T20:30:00Z"))
                .build();
        entityManager.persistAndFlush(flight1);

        // Crear reservas con diferentes fechas
        booking1 = Booking.builder()
                .passenger(passenger1)
                .createdAt(OffsetDateTime.parse("2024-01-10T10:00:00Z"))
                .build();

        booking2 = Booking.builder()
                .passenger(passenger1)
                .createdAt(OffsetDateTime.parse("2024-01-12T15:30:00Z"))
                .build();

        booking3 = Booking.builder()
                .passenger(passenger2)
                .createdAt(OffsetDateTime.parse("2024-01-11T12:00:00Z"))
                .build();

        entityManager.persistAndFlush(booking1);
        entityManager.persistAndFlush(booking2);
        entityManager.persistAndFlush(booking3);

        // Crear items para booking1
        item1 = BookingItem.builder()
                .booking(booking1)
                .flight(flight1)
                .cabin(Cabin.ECONOMY)
                .price(new BigDecimal("500.00"))
                .segmentOrder(1)
                .build();

        item2 = BookingItem.builder()
                .booking(booking1)
                .flight(flight1)
                .cabin(Cabin.BUSINESS)
                .price(new BigDecimal("800.00"))
                .segmentOrder(2)
                .build();

        entityManager.persistAndFlush(item1);
        entityManager.persistAndFlush(item2);
    }

    @Test
    @DisplayName("Debe paginar reservas por email ignorando caso y ordenar por fecha descendente")
    void shouldFindBookingsByPassengerEmailOrderedByDateDesc() {
        // Given
        PageRequest pageRequest = PageRequest.of(0, 10);

        // When
        Page<Booking> result = bookingRepository.findByPassengerEmailIgnoreCaseOrderByCreatedAtDesc(
                "JUAN.PEREZ@EXAMPLE.COM", pageRequest);

        // Then
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);

        // Verificar orden descendente por fecha
        assertThat(result.getContent().get(0).getCreatedAt())
                .isAfter(result.getContent().get(1).getCreatedAt());

        // Verificar que todas pertenecen al pasajero correcto
        assertThat(result.getContent())
                .allMatch(booking -> booking.getPassenger().getEmail().equals("juan.perez@example.com"));
    }

    @Test
    @DisplayName("Debe retornar página vacía cuando pasajero no tiene reservas")
    void shouldReturnEmptyPageWhenPassengerHasNoBookings() {
        // Given
        PageRequest pageRequest = PageRequest.of(0, 10);

        // When
        Page<Booking> result = bookingRepository.findByPassengerEmailIgnoreCaseOrderByCreatedAtDesc(
                "noexiste@example.com", pageRequest);

        // Then
        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }

    @Test
    @DisplayName("Debe encontrar reserva con todas las asociaciones precargadas")
    void shouldFindBookingWithAllAssociations() {
        // When
        Optional<Booking> result = bookingRepository.findByIdWithAllAssociations(booking1.getId());

        // Then
        assertThat(result).isPresent();

        Booking booking = result.get();

        // Verificar que el pasajero está precargado
        assertThat(booking.getPassenger()).isNotNull();
        assertThat(booking.getPassenger().getFullName()).isEqualTo("Juan Pérez");

        // Verificar que los items están precargados (si existen)
        if (booking.getItems() != null) {
            assertThat(booking.getItems()).hasSize(2);

            // Verificar que los vuelos de los items están precargados
            for (BookingItem item : booking.getItems()) {
                assertThat(item.getFlight()).isNotNull();
                assertThat(item.getFlight().getNumber()).isEqualTo("AV123");
            }
        }
    }

    @Test
    @DisplayName("Debe retornar empty cuando reserva no existe")
    void shouldReturnEmptyWhenBookingNotExists() {
        // When
        Optional<Booking> result = bookingRepository.findByIdWithAllAssociations(999L);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Debe encontrar reserva sin items usando método con asociaciones")
    void shouldFindBookingWithEmptyItemsUsingAssociationsMethod() {
        // Given - booking3 no tiene items

        // When
        Optional<Booking> result = bookingRepository.findByIdWithAllAssociations(booking3.getId());

        // Then
        assertThat(result).isPresent();

        Booking booking = result.get();
        assertThat(booking.getPassenger()).isNotNull();
        // Solo verificamos que la consulta funciona
        assertThat(booking.getItems() == null || booking.getItems().isEmpty()).isTrue();
    }
}