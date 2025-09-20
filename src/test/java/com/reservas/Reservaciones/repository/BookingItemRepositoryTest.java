package com.reservas.Reservaciones.repository;

import com.reservas.Reservaciones.Entities.*;
import com.reservas.Reservaciones.Repository.BookingItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("BookingItemRepository Integration Tests")
class BookingItemRepositoryTest extends BaseRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BookingItemRepository bookingItemRepository;

    private Booking booking1;
    private Booking booking2;
    private Flight flight1;
    private Flight flight2;
    private BookingItem item1;
    private BookingItem item2;
    private BookingItem item3;
    private BookingItem item4;

    @BeforeEach
    void setUp() {
        entityManager.clear();

        // Crear datos base
        Passenger passenger = Passenger.builder()
                .fullName("Juan Pérez")
                .email("juan.perez@example.com")
                .build();
        entityManager.persistAndFlush(passenger);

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

        // Crear vuelos
        flight1 = Flight.builder()
                .number("AV123")
                .airline(airline)
                .origin(bogota)
                .destination(madrid)
                .departureTime(OffsetDateTime.parse("2024-01-15T08:30:00Z"))
                .arrivalTime(OffsetDateTime.parse("2024-01-15T20:30:00Z"))
                .build();

        flight2 = Flight.builder()
                .number("AV456")
                .airline(airline)
                .origin(madrid)
                .destination(bogota)
                .departureTime(OffsetDateTime.parse("2024-01-16T10:00:00Z"))
                .arrivalTime(OffsetDateTime.parse("2024-01-16T22:00:00Z"))
                .build();

        entityManager.persistAndFlush(flight1);
        entityManager.persistAndFlush(flight2);

        // Crear reservas
        booking1 = Booking.builder()
                .passenger(passenger)
                .createdAt(OffsetDateTime.now())
                .build();

        booking2 = Booking.builder()
                .passenger(passenger)
                .createdAt(OffsetDateTime.now())
                .build();

        entityManager.persistAndFlush(booking1);
        entityManager.persistAndFlush(booking2);

        // Crear items para booking1 (con orden específico)
        item1 = BookingItem.builder()
                .booking(booking1)
                .flight(flight1)
                .cabin(Cabin.ECONOMY)
                .price(new BigDecimal("500.00"))
                .segmentOrder(2) // Orden 2
                .build();

        item2 = BookingItem.builder()
                .booking(booking1)
                .flight(flight2)
                .cabin(Cabin.BUSINESS)
                .price(new BigDecimal("800.00"))
                .segmentOrder(1) // Orden 1
                .build();

        // Items para flight1 con diferentes cabinas
        item3 = BookingItem.builder()
                .booking(booking2)
                .flight(flight1)
                .cabin(Cabin.ECONOMY)
                .price(new BigDecimal("500.00"))
                .segmentOrder(1)
                .build();

        item4 = BookingItem.builder()
                .booking(booking2)
                .flight(flight1)
                .cabin(Cabin.ECONOMY)
                .price(new BigDecimal("500.00"))
                .segmentOrder(2)
                .build();

        entityManager.persistAndFlush(item1);
        entityManager.persistAndFlush(item2);
        entityManager.persistAndFlush(item3);
        entityManager.persistAndFlush(item4);
    }

    @Test
    @DisplayName("Debe encontrar items de reserva ordenados por segmentOrder")
    void shouldFindBookingItemsOrderedBySegmentOrder() {
        // When
        List<BookingItem> result = bookingItemRepository.findByBookingIdOrderBySegmentOrder(booking1.getId());

        // Then
        assertThat(result).hasSize(2);

        // Verificar orden correcto (segmentOrder 1, luego 2)
        assertThat(result.get(0).getSegmentOrder()).isEqualTo(1);
        assertThat(result.get(0).getFlight().getNumber()).isEqualTo("AV456");

        assertThat(result.get(1).getSegmentOrder()).isEqualTo(2);
        assertThat(result.get(1).getFlight().getNumber()).isEqualTo("AV123");
    }

    @Test
    @DisplayName("Debe retornar lista vacía para reserva sin items")
    void shouldReturnEmptyListForBookingWithoutItems() {
        // Given - crear reserva sin items
        Passenger newPassenger = Passenger.builder()
                .fullName("Ana López")
                .email("ana.lopez@example.com")
                .build();
        entityManager.persistAndFlush(newPassenger);

        Booking emptyBooking = Booking.builder()
                .passenger(newPassenger)
                .createdAt(OffsetDateTime.now())
                .build();
        entityManager.persistAndFlush(emptyBooking);

        // When
        List<BookingItem> result = bookingItemRepository.findByBookingIdOrderBySegmentOrder(emptyBooking.getId());

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Debe calcular el total de la reserva correctamente")
    void shouldCalculateBookingTotalCorrectly() {
        // When
        BigDecimal total = bookingItemRepository.calculateBookingTotal(booking1.getId());

        // Then
        // booking1 tiene items de $500.00 + $800.00 = $1300.00
        assertThat(total).isEqualByComparingTo(new BigDecimal("1300.00"));
    }

    @Test
    @DisplayName("Debe retornar 0 para reserva sin items al calcular total")
    void shouldReturn0ForBookingWithoutItemsWhenCalculatingTotal() {
        // Given - crear reserva sin items
        Passenger newPassenger = Passenger.builder()
                .fullName("Ana López")
                .email("ana.lopez@example.com")
                .build();
        entityManager.persistAndFlush(newPassenger);

        Booking emptyBooking = Booking.builder()
                .passenger(newPassenger)
                .createdAt(OffsetDateTime.now())
                .build();
        entityManager.persistAndFlush(emptyBooking);

        // When
        BigDecimal total = bookingItemRepository.calculateBookingTotal(emptyBooking.getId());

        // Then
        assertThat(total).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Debe contar asientos vendidos por vuelo y cabina")
    void shouldCountSoldSeatsByFlightAndCabin() {
        // When
        long economySeats = bookingItemRepository.countSoldSeats(flight1.getId(), Cabin.ECONOMY);
        long businessSeats = bookingItemRepository.countSoldSeats(flight1.getId(), Cabin.BUSINESS);
        long premiumSeats = bookingItemRepository.countSoldSeats(flight1.getId(), Cabin.PREMIUM);

        // Then
        // flight1 tiene 2 items en ECONOMY (item1 e item3) y 0 en BUSINESS
        assertThat(economySeats).isEqualTo(3);
        assertThat(businessSeats).isEqualTo(0);
        assertThat(premiumSeats).isEqualTo(0);
    }

    @Test
    @DisplayName("Debe retornar 0 para vuelo sin asientos vendidos")
    void shouldReturn0ForFlightWithoutSoldSeats() {
        // Given - crear vuelo sin items
        Airport newAirport = Airport.builder()
                .code("CTG")
                .name("Rafael Núñez")
                .city("Cartagena")
                .build();
        entityManager.persistAndFlush(newAirport);

        Airline airline = entityManager.find(Airline.class,
                entityManager.persistAndGetId(Airline.builder().code("CO").name("Copa").build()));

        Flight newFlight = Flight.builder()
                .number("CO789")
                .airline(airline)
                .origin(newAirport)
                .destination(newAirport)
                .departureTime(OffsetDateTime.now().plusDays(1))
                .arrivalTime(OffsetDateTime.now().plusDays(1).plusHours(2))
                .build();
        entityManager.persistAndFlush(newFlight);

        // When
        long soldSeats = bookingItemRepository.countSoldSeats(newFlight.getId(), Cabin.ECONOMY);

        // Then
        assertThat(soldSeats).isEqualTo(0);
    }
}
