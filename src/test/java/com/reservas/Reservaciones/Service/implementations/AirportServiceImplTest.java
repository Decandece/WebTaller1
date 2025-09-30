package com.reservas.Reservaciones.Service.implementations;

import com.reservas.Reservaciones.Dto.AirportDto;
import com.reservas.Reservaciones.Entities.Airport;
import com.reservas.Reservaciones.Repository.AirportRepository;
import com.reservas.Reservaciones.mapper.AirportMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AirportServiceImplTest {

    @Mock
    AirportRepository airportRepository;

    @Mock
    AirportMapper airportMapper;

    @InjectMocks
    AirportServiceImpl service;

    @Test
    void shouldCreateAirportAndReturnResponse() {
        // Given
        var req = new AirportDto.AirportCreateRequest("BOG", "El Dorado", "Bogotá");
        var airportEntity = Airport.builder()
                .code("BOG")
                .name("El Dorado")
                .city("Bogotá")
                .build();
        var expectedResponse = new AirportDto.AirportResponse(1L, "BOG", "El Dorado", "Bogotá");

        when(airportMapper.toEntity(req)).thenReturn(airportEntity);
        when(airportRepository.save(any())).thenAnswer(inv -> {
            Airport a = inv.getArgument(0);
            a.setId(1L);
            return a;
        });
        when(airportMapper.toResponse(any())).thenReturn(expectedResponse);

        // When
        var result = service.create(req);

        // Then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo("BOG");
        assertThat(result.name()).isEqualTo("El Dorado");
        assertThat(result.city()).isEqualTo("Bogotá");
        verify(airportRepository).save(any(Airport.class));
        verify(airportMapper).toEntity(req);
        verify(airportMapper).toResponse(any());
    }

    @Test
    void shouldUpdateAirport() {
        // Given
        var existingAirport = Airport.builder()
                .id(1L)
                .code("BOG")
                .name("Old Name")
                .city("Old City")
                .build();
        var updateReq = new AirportDto.AirportUpdateRequest("BOG", "El Dorado", "Bogotá");
        var expectedResponse = new AirportDto.AirportResponse(1L, "BOG", "El Dorado", "Bogotá");

        when(airportRepository.findById(1L)).thenReturn(Optional.of(existingAirport));
        when(airportRepository.save(any())).thenReturn(existingAirport);
        when(airportMapper.toResponse(any())).thenReturn(expectedResponse);

        // When
        var result = service.update(1L, updateReq);

        // Then
        assertThat(result.name()).isEqualTo("El Dorado");
        assertThat(result.city()).isEqualTo("Bogotá");
        verify(airportMapper).updateEntity(existingAirport, updateReq);
        verify(airportRepository).save(existingAirport);
    }

    @Test
    void shouldFindAllAirportsMapping() {
        // Given
        var airports = List.of(
                Airport.builder().id(1L).code("BOG").name("El Dorado").city("Bogotá").build(),
                Airport.builder().id(2L).code("LIM").name("Jorge Chávez").city("Lima").build());

        var responses = List.of(
                new AirportDto.AirportResponse(1L, "BOG", "El Dorado", "Bogotá"),
                new AirportDto.AirportResponse(2L, "LIM", "Jorge Chávez", "Lima"));

        when(airportRepository.findAll()).thenReturn(airports);
        when(airportMapper.toResponse(airports.get(0))).thenReturn(responses.get(0));
        when(airportMapper.toResponse(airports.get(1))).thenReturn(responses.get(1));

        // When
        var result = service.findAll();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).extracting(AirportDto.AirportResponse::code)
                .containsExactly("BOG", "LIM");
        assertThat(result).extracting(AirportDto.AirportResponse::city)
                .containsExactly("Bogotá", "Lima");
    }

    @Test
    void shouldFindAirportById() {
        // Given
        var airport = Airport.builder().id(1L).code("BOG").name("El Dorado").city("Bogotá").build();
        var expectedResponse = new AirportDto.AirportResponse(1L, "BOG", "El Dorado", "Bogotá");

        when(airportRepository.findById(1L)).thenReturn(Optional.of(airport));
        when(airportMapper.toResponse(airport)).thenReturn(expectedResponse);

        // When
        var result = service.findById(1L);

        // Then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo("BOG");
        verify(airportRepository).findById(1L);
        verify(airportMapper).toResponse(airport);
    }

    @Test
    void shouldThrowExceptionWhenAirportNotFound() {
        // Given
        when(airportRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Airport not found with id: 999");
    }

    @Test
    void shouldDeleteAirportWhenExists() {
        // Given
        when(airportRepository.existsById(1L)).thenReturn(true);

        // When
        service.deleteById(1L);

        // Then
        verify(airportRepository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentAirport() {
        // Given
        when(airportRepository.existsById(999L)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.deleteById(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Airport not found with id: 999");
    }
}
