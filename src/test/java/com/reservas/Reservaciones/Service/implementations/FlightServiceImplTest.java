package com.reservas.Reservaciones.Service.implementations;

import com.reservas.Reservaciones.Dto.FlightDto;
import com.reservas.Reservaciones.Entities.Airline;
import com.reservas.Reservaciones.Entities.Airport;
import com.reservas.Reservaciones.Entities.Flight;
import com.reservas.Reservaciones.Entities.Tag;
import com.reservas.Reservaciones.Repository.AirlineRepository;
import com.reservas.Reservaciones.Repository.AirportRepository;
import com.reservas.Reservaciones.Repository.FlightRepository;
import com.reservas.Reservaciones.Repository.TagRepository;
import com.reservas.Reservaciones.mapper.FlightMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlightServiceImplTest {

    @Mock
    FlightRepository flightRepository;

    @Mock
    AirlineRepository airlineRepository;

    @Mock
    AirportRepository airportRepository;

    @Mock
    TagRepository tagRepository;

    @Mock
    FlightMapper flightMapper;

    @InjectMocks
    FlightServiceImpl service;

    @Test
    void shouldCreateFlightWithRelationsAndReturnResponse() {
        // Given
        var departure = OffsetDateTime.now().plusDays(1);
        var arrival = departure.plusHours(2);
        var req = new FlightDto.FlightCreateRequest(
                "AV123", departure, arrival, 1L, 2L, 3L, Set.of(4L));

        var airline = Airline.builder().id(1L).code("AV").name("Avianca").build();
        var origin = Airport.builder().id(2L).code("BOG").name("El Dorado").city("Bogotá").build();
        var destination = Airport.builder().id(3L).code("LIM").name("Jorge Chávez").city("Lima").build();
        var tag = Tag.builder().id(4L).name("Internacional").build();

        var flight = Flight.builder()
                .number("AV123")
                .departureTime(departure)
                .arrivalTime(arrival)
                .build();

        var expectedResponse = new FlightDto.FlightResponse(
                1L, "AV123", departure, arrival, null, null, null, null);

        when(flightMapper.toEntity(req)).thenReturn(flight);
        when(airlineRepository.findById(1L)).thenReturn(Optional.of(airline));
        when(airportRepository.findById(2L)).thenReturn(Optional.of(origin));
        when(airportRepository.findById(3L)).thenReturn(Optional.of(destination));
        when(tagRepository.findById(4L)).thenReturn(Optional.of(tag));
        when(flightRepository.save(any())).thenAnswer(inv -> {
            Flight f = inv.getArgument(0);
            f.setId(1L);
            return f;
        });
        when(flightMapper.toResponse(any())).thenReturn(expectedResponse);

        // When
        var result = service.create(req);

        // Then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.number()).isEqualTo("AV123");
        verify(airlineRepository).findById(1L);
        verify(airportRepository).findById(2L);
        verify(airportRepository).findById(3L);
        verify(tagRepository).findById(4L);
        verify(flightRepository).save(any(Flight.class));
    }

    @Test
    void shouldThrowExceptionWhenAirlineNotFound() {
        // Given
        var req = new FlightDto.FlightCreateRequest(
                "AV123", OffsetDateTime.now(), OffsetDateTime.now().plusHours(2),
                999L, 1L, 2L, Set.of());
        var flight = Flight.builder().build();

        when(flightMapper.toEntity(req)).thenReturn(flight);
        when(airlineRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.create(req))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Airline not found with id: 999");
    }

    @Test
    void shouldThrowExceptionWhenOriginAirportNotFound() {
        // Given
        var req = new FlightDto.FlightCreateRequest(
                "AV123", OffsetDateTime.now(), OffsetDateTime.now().plusHours(2),
                1L, 999L, 2L, Set.of());
        var flight = Flight.builder().build();
        var airline = Airline.builder().id(1L).build();

        when(flightMapper.toEntity(req)).thenReturn(flight);
        when(airlineRepository.findById(1L)).thenReturn(Optional.of(airline));
        when(airportRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.create(req))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Origin airport not found with id: 999");
    }

    @Test
    void shouldUpdateFlightAndRelations() {
        // Given
        var departure = OffsetDateTime.now().plusDays(2);
        var arrival = departure.plusHours(3);
        var updateReq = new FlightDto.FlightUpdateRequest(
                "AV456", departure, arrival, 2L, 3L, 4L, Set.of(5L));

        var existingFlight = Flight.builder()
                .id(1L)
                .number("AV123")
                .build();

        var newAirline = Airline.builder().id(2L).code("LA").name("LATAM").build();
        var newOrigin = Airport.builder().id(3L).code("MDE").name("Rionegro").city("Medellín").build();
        var newDestination = Airport.builder().id(4L).code("CCS").name("Maiquetía").city("Caracas").build();
        var newTag = Tag.builder().id(5L).name("Regional").build();

        var expectedResponse = new FlightDto.FlightResponse(
                1L, "AV456", departure, arrival, null, null, null, null);

        when(flightRepository.findById(1L)).thenReturn(Optional.of(existingFlight));
        when(airlineRepository.findById(2L)).thenReturn(Optional.of(newAirline));
        when(airportRepository.findById(3L)).thenReturn(Optional.of(newOrigin));
        when(airportRepository.findById(4L)).thenReturn(Optional.of(newDestination));
        when(tagRepository.findById(5L)).thenReturn(Optional.of(newTag));
        when(flightRepository.save(any())).thenReturn(existingFlight);
        when(flightMapper.toResponse(any())).thenReturn(expectedResponse);

        // When
        var result = service.update(1L, updateReq);

        // Then
        assertThat(result.number()).isEqualTo("AV456");
        verify(flightMapper).updateEntity(existingFlight, updateReq);
        verify(airlineRepository).findById(2L);
        verify(airportRepository).findById(3L);
        verify(airportRepository).findById(4L);
        verify(tagRepository).findById(5L);
        verify(flightRepository).save(existingFlight);
    }

    @Test
    void shouldFindAllFlightsMapping() {
        // Given
        var flights = List.of(
                Flight.builder().id(1L).number("AV123").build(),
                Flight.builder().id(2L).number("AV456").build());

        var responses = List.of(
                new FlightDto.FlightResponse(1L, "AV123", null, null, null, null, null, null),
                new FlightDto.FlightResponse(2L, "AV456", null, null, null, null, null, null));

        when(flightRepository.findAll()).thenReturn(flights);
        when(flightMapper.toResponse(flights.get(0))).thenReturn(responses.get(0));
        when(flightMapper.toResponse(flights.get(1))).thenReturn(responses.get(1));

        // When
        var result = service.findAll();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).extracting(FlightDto.FlightResponse::number)
                .containsExactly("AV123", "AV456");
    }

    @Test
    void shouldDeleteFlightWhenExists() {
        // Given
        when(flightRepository.existsById(1L)).thenReturn(true);

        // When
        service.deleteById(1L);

        // Then
        verify(flightRepository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentFlight() {
        // Given
        when(flightRepository.existsById(999L)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.deleteById(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Flight not found with id: 999");
    }
}
