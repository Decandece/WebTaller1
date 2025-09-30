package com.reservas.Reservaciones.Service.implementations;

import com.reservas.Reservaciones.Dto.AirlineDto;
import com.reservas.Reservaciones.Entities.Airline;
import com.reservas.Reservaciones.Repository.AirlineRepository;
import com.reservas.Reservaciones.mapper.AirlineMapper;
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
class AirlineServiceImplTest {

    @Mock
    AirlineRepository airlineRepository;

    @Mock
    AirlineMapper airlineMapper;

    @InjectMocks
    AirlineServiceImpl service;

    @Test
    void shouldCreateAirlineAndReturnResponse() {
        // Given
        var req = new AirlineDto.AirlineCreateRequest("AV", "Avianca");
        var airlineEntity = Airline.builder().code("AV").name("Avianca").build();
        var expectedResponse = new AirlineDto.AirlineResponse(1L, "AV", "Avianca");

        when(airlineRepository.findByCode("AV")).thenReturn(Optional.empty());
        when(airlineMapper.toEntity(req)).thenReturn(airlineEntity);
        when(airlineRepository.save(any())).thenAnswer(inv -> {
            Airline a = inv.getArgument(0);
            a.setId(1L);
            return a;
        });
        when(airlineMapper.toResponse(any())).thenReturn(expectedResponse);

        // When
        var result = service.create(req);

        // Then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo("AV");
        assertThat(result.name()).isEqualTo("Avianca");
        verify(airlineRepository).findByCode("AV");
        verify(airlineRepository).save(any(Airline.class));
    }

    @Test
    void shouldThrowExceptionWhenCodeAlreadyExists() {
        // Given
        var req = new AirlineDto.AirlineCreateRequest("AV", "Another Airline");
        var existingAirline = Airline.builder().id(1L).code("AV").name("Avianca").build();

        when(airlineRepository.findByCode("AV")).thenReturn(Optional.of(existingAirline));

        // When & Then
        assertThatThrownBy(() -> service.create(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Airline with code AV already exists");
    }

    @Test
    void shouldUpdateAirlineWhenCodeIsAvailable() {
        // Given
        var existingAirline = Airline.builder()
                .id(1L)
                .code("AV")
                .name("Old Name")
                .build();
        var updateReq = new AirlineDto.AirlineUpdateRequest("LA", "LATAM");
        var expectedResponse = new AirlineDto.AirlineResponse(1L, "LA", "LATAM");

        when(airlineRepository.findById(1L)).thenReturn(Optional.of(existingAirline));
        when(airlineRepository.findByCode("LA")).thenReturn(Optional.empty());
        when(airlineRepository.save(any())).thenReturn(existingAirline);
        when(airlineMapper.toResponse(any())).thenReturn(expectedResponse);

        // When
        var result = service.update(1L, updateReq);

        // Then
        assertThat(result.code()).isEqualTo("LA");
        assertThat(result.name()).isEqualTo("LATAM");
        verify(airlineMapper).updateEntity(existingAirline, updateReq);
        verify(airlineRepository).save(existingAirline);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingToExistingCode() {
        // Given
        var existingAirline = Airline.builder().id(1L).code("AV").name("Avianca").build();
        var anotherAirline = Airline.builder().id(2L).code("LA").name("LATAM").build();
        var updateReq = new AirlineDto.AirlineUpdateRequest("LA", "New Name");

        when(airlineRepository.findById(1L)).thenReturn(Optional.of(existingAirline));
        when(airlineRepository.findByCode("LA")).thenReturn(Optional.of(anotherAirline));

        // When & Then
        assertThatThrownBy(() -> service.update(1L, updateReq))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Airline code LA is already in use");
    }

    @Test
    void shouldAllowUpdateWithSameCode() {
        // Given
        var existingAirline = Airline.builder().id(1L).code("AV").name("Old Name").build();
        var updateReq = new AirlineDto.AirlineUpdateRequest("AV", "New Name");
        var expectedResponse = new AirlineDto.AirlineResponse(1L, "AV", "New Name");

        when(airlineRepository.findById(1L)).thenReturn(Optional.of(existingAirline));
        when(airlineRepository.findByCode("AV")).thenReturn(Optional.of(existingAirline));
        when(airlineRepository.save(any())).thenReturn(existingAirline);
        when(airlineMapper.toResponse(any())).thenReturn(expectedResponse);

        // When
        var result = service.update(1L, updateReq);

        // Then
        assertThat(result.name()).isEqualTo("New Name");
        verify(airlineMapper).updateEntity(existingAirline, updateReq);
    }

    @Test
    void shouldFindAllAirlinesMapping() {
        // Given
        var airlines = List.of(
                Airline.builder().id(1L).code("AV").name("Avianca").build(),
                Airline.builder().id(2L).code("LA").name("LATAM").build());

        var responses = List.of(
                new AirlineDto.AirlineResponse(1L, "AV", "Avianca"),
                new AirlineDto.AirlineResponse(2L, "LA", "LATAM"));

        when(airlineRepository.findAll()).thenReturn(airlines);
        when(airlineMapper.toResponse(airlines.get(0))).thenReturn(responses.get(0));
        when(airlineMapper.toResponse(airlines.get(1))).thenReturn(responses.get(1));

        // When
        var result = service.findAll();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).extracting(AirlineDto.AirlineResponse::code)
                .containsExactly("AV", "LA");
    }

    @Test
    void shouldThrowExceptionWhenAirlineNotFound() {
        // Given
        when(airlineRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Airline not found with id: 999");
    }

    @Test
    void shouldDeleteAirlineWhenExists() {
        // Given
        when(airlineRepository.existsById(1L)).thenReturn(true);

        // When
        service.deleteById(1L);

        // Then
        verify(airlineRepository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentAirline() {
        // Given
        when(airlineRepository.existsById(999L)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.deleteById(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Airline not found with id: 999");
    }
}
