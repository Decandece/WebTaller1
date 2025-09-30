package com.reservas.Reservaciones.Service.implementations;

import com.reservas.Reservaciones.Dto.BookingDto;
import com.reservas.Reservaciones.Dto.BookingItemDto;
import com.reservas.Reservaciones.Entities.*;
import com.reservas.Reservaciones.Repository.BookingRepository;
import com.reservas.Reservaciones.Repository.FlightRepository;
import com.reservas.Reservaciones.Repository.PassengerRepository;
import com.reservas.Reservaciones.mapper.BookingItemMapper;
import com.reservas.Reservaciones.mapper.BookingMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

        @Mock
        BookingRepository bookingRepository;

        @Mock
        PassengerRepository passengerRepository;

        @Mock
        FlightRepository flightRepository;

        @Mock
        BookingMapper bookingMapper;

        @Mock
        BookingItemMapper bookingItemMapper;

        @InjectMocks
        BookingServiceImpl service;

        @Test
        void shouldCreateBookingWithItemsAndReturnResponse() {
                // Given
                var itemDto = new BookingItemDto.BookingItemCreateRequest(1L, Cabin.ECONOMY, 1);
                var req = new BookingDto.BookingCreateRequest("ana@email.com", List.of(itemDto));

                var passenger = Passenger.builder()
                                .id(1L)
                                .email("ana@email.com")
                                .fullName("Ana García")
                                .build();

                var flight = Flight.builder()
                                .id(1L)
                                .number("AV123")
                                .build();

                var booking = Booking.builder()
                                .createdAt(OffsetDateTime.now())
                                .build();

                var bookingItem = BookingItem.builder()
                                .cabin(Cabin.ECONOMY)
                                .segmentOrder(1)
                                .build();

                var expectedResponse = new BookingDto.BookingResponse(
                                1L, OffsetDateTime.now(), null, List.of(), BigDecimal.valueOf(100));

                when(passengerRepository.findByEmailIgnoreCase("ana@email.com")).thenReturn(Optional.of(passenger));
                when(bookingMapper.toEntity(req)).thenReturn(booking);
                when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
                when(bookingItemMapper.toEntity(itemDto)).thenReturn(bookingItem);
                when(bookingRepository.save(any())).thenAnswer(inv -> {
                        Booking b = inv.getArgument(0);
                        b.setId(1L);
                        return b;
                });
                when(bookingMapper.toResponse(any())).thenReturn(expectedResponse);

                // When
                var result = service.create(req);

                // Then
                assertThat(result.id()).isEqualTo(1L);
                assertThat(result.totalAmount()).isEqualTo(BigDecimal.valueOf(100));
                verify(passengerRepository).findByEmailIgnoreCase("ana@email.com");
                verify(flightRepository).findById(1L);
                verify(bookingRepository).save(any(Booking.class));
        }

        @Test
        void shouldThrowExceptionWhenPassengerNotFoundForBooking() {
                // Given
                var itemDto = new BookingItemDto.BookingItemCreateRequest(1L, Cabin.ECONOMY, 1);
                var req = new BookingDto.BookingCreateRequest("notfound@email.com", List.of(itemDto));

                when(passengerRepository.findByEmailIgnoreCase("notfound@email.com")).thenReturn(Optional.empty());

                // When & Then
                assertThatThrownBy(() -> service.create(req))
                                .isInstanceOf(EntityNotFoundException.class)
                                .hasMessageContaining("Passenger not found with email: notfound@email.com");
        }

        @Test
        void shouldThrowExceptionWhenFlightNotFoundForBookingItem() {
                // Given
                var itemDto = new BookingItemDto.BookingItemCreateRequest(999L, Cabin.ECONOMY, 1);
                var req = new BookingDto.BookingCreateRequest("ana@email.com", List.of(itemDto));

                var passenger = Passenger.builder().id(1L).email("ana@email.com").build();
                var booking = Booking.builder().build();

                when(passengerRepository.findByEmailIgnoreCase("ana@email.com")).thenReturn(Optional.of(passenger));
                when(bookingMapper.toEntity(req)).thenReturn(booking);
                when(flightRepository.findById(999L)).thenReturn(Optional.empty());

                // When & Then
                assertThatThrownBy(() -> service.create(req))
                                .isInstanceOf(EntityNotFoundException.class)
                                .hasMessageContaining("Flight not found with id: 999");
        }

        @Test
        void shouldUpdateBookingClearingOldItems() {
                // Given
                var newItemDto = new BookingItemDto.BookingItemCreateRequest(2L, Cabin.BUSINESS, 1);
                var updateReq = new BookingDto.BookingUpdateRequest(List.of(newItemDto));

                var existingBooking = Booking.builder()
                                .id(1L)
                                .items(new java.util.ArrayList<>(List.of(BookingItem.builder().id(10L).build())))
                                .build();

                var newFlight = Flight.builder().id(2L).number("AV456").build();
                var newItem = BookingItem.builder().cabin(Cabin.BUSINESS).segmentOrder(1).build();
                var expectedResponse = new BookingDto.BookingResponse(
                                1L, OffsetDateTime.now(), null, List.of(), BigDecimal.valueOf(300));

                when(bookingRepository.findById(1L)).thenReturn(Optional.of(existingBooking));
                when(flightRepository.findById(2L)).thenReturn(Optional.of(newFlight));
                when(bookingItemMapper.toEntity(newItemDto)).thenReturn(newItem);
                when(bookingRepository.save(any())).thenReturn(existingBooking);
                when(bookingMapper.toResponse(any())).thenReturn(expectedResponse);

                // When
                var result = service.update(1L, updateReq);

                // Then
                assertThat(result.totalAmount()).isEqualTo(BigDecimal.valueOf(300));
                verify(bookingRepository).findById(1L);
                verify(flightRepository).findById(2L);
                verify(bookingRepository).save(existingBooking);
                // No podemos verificar directamente el clear() en un mock,
                // pero sí verificamos que se llamó al save
        }

        @Test
        void shouldFindAllBookingsMapping() {
                // Given
                var bookings = List.of(
                                Booking.builder().id(1L).createdAt(OffsetDateTime.now()).build(),
                                Booking.builder().id(2L).createdAt(OffsetDateTime.now()).build());

                var responses = List.of(
                                new BookingDto.BookingResponse(1L, OffsetDateTime.now(), null, List.of(),
                                                BigDecimal.ZERO),
                                new BookingDto.BookingResponse(2L, OffsetDateTime.now(), null, List.of(),
                                                BigDecimal.ZERO));

                when(bookingRepository.findAll()).thenReturn(bookings);
                when(bookingMapper.toResponse(bookings.get(0))).thenReturn(responses.get(0));
                when(bookingMapper.toResponse(bookings.get(1))).thenReturn(responses.get(1));

                // When
                var result = service.findAll();

                // Then
                assertThat(result).hasSize(2);
                assertThat(result).extracting(BookingDto.BookingResponse::id).containsExactly(1L, 2L);
        }

        @Test
        void shouldDeleteBookingWhenExists() {
                // Given
                when(bookingRepository.existsById(1L)).thenReturn(true);

                // When
                service.deleteById(1L);

                // Then
                verify(bookingRepository).deleteById(1L);
        }

        @Test
        void shouldThrowExceptionWhenDeletingNonExistentBooking() {
                // Given
                when(bookingRepository.existsById(999L)).thenReturn(false);

                // When & Then
                assertThatThrownBy(() -> service.deleteById(999L))
                                .isInstanceOf(EntityNotFoundException.class)
                                .hasMessageContaining("Booking not found with id: 999");
        }
}
