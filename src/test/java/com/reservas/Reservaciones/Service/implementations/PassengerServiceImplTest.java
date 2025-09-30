package com.reservas.Reservaciones.Service.implementations;

import com.reservas.Reservaciones.Dto.PassengerDto;
import com.reservas.Reservaciones.Entities.Passenger;
import com.reservas.Reservaciones.Entities.PassengerProfile;
import com.reservas.Reservaciones.Repository.PassengerRepository;
import com.reservas.Reservaciones.mapper.PassengerMapper;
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
class PassengerServiceImplTest {

    @Mock
    PassengerRepository passengerRepository;

    @Mock
    PassengerMapper passengerMapper;

    @InjectMocks
    PassengerServiceImpl service;

    @Test
    void shouldCreatePassengerAndReturnResponse() {
        // Given
        var req = new PassengerDto.PassengerCreateRequest("Ana García", "ana@email.com", "+57", "300123456");
        var passengerEntity = Passenger.builder()
                .fullName("Ana García")
                .email("ana@email.com")
                .profile(PassengerProfile.builder().phone("+57").countryCode("300123456").build())
                .build();
        var expectedResponse = new PassengerDto.PassengerResponse(
                1L, "Ana García", "ana@email.com", null);

        when(passengerMapper.toEntity(req)).thenReturn(passengerEntity);
        when(passengerRepository.save(any())).thenAnswer(inv -> {
            Passenger p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });
        when(passengerMapper.toResponse(any())).thenReturn(expectedResponse);

        // When
        var result = service.create(req);

        // Then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.fullName()).isEqualTo("Ana García");
        assertThat(result.email()).isEqualTo("ana@email.com");
        verify(passengerRepository).save(any(Passenger.class));
        verify(passengerMapper).toEntity(req);
        verify(passengerMapper).toResponse(any());
    }

    @Test
    void shouldUpdatePassengerProfile() {
        // Given
        var existingPassenger = Passenger.builder()
                .id(1L)
                .fullName("Old Name")
                .email("old@email.com")
                .profile(PassengerProfile.builder().phone("old").countryCode("old").build())
                .build();

        var updateRequest = new PassengerDto.PassengerUpdateRequest(
                "New Name", "new@email.com", "new", "new");

        var expectedResponse = new PassengerDto.PassengerResponse(
                1L, "New Name", "new@email.com", null);

        when(passengerRepository.findById(1L)).thenReturn(Optional.of(existingPassenger));
        when(passengerRepository.save(any())).thenReturn(existingPassenger);
        when(passengerMapper.toResponse(any())).thenReturn(expectedResponse);

        // When
        var result = service.update(1L, updateRequest);

        // Then
        assertThat(result.fullName()).isEqualTo("New Name");
        assertThat(result.email()).isEqualTo("new@email.com");
        verify(passengerMapper).updateEntity(existingPassenger, updateRequest);
        verify(passengerRepository).save(existingPassenger);
    }

    @Test
    void shouldFindAllPassengers() {
        // Given
        var passengers = List.of(
                Passenger.builder().id(1L).fullName("Ana").email("ana@email.com").build(),
                Passenger.builder().id(2L).fullName("Carlos").email("carlos@email.com").build());

        var responses = List.of(
                new PassengerDto.PassengerResponse(1L, "Ana", "ana@email.com", null),
                new PassengerDto.PassengerResponse(2L, "Carlos", "carlos@email.com", null));

        when(passengerRepository.findAll()).thenReturn(passengers);
        when(passengerMapper.toResponse(passengers.get(0))).thenReturn(responses.get(0));
        when(passengerMapper.toResponse(passengers.get(1))).thenReturn(responses.get(1));

        // When
        var result = service.findAll();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).fullName()).isEqualTo("Ana");
        assertThat(result.get(1).fullName()).isEqualTo("Carlos");
    }

    @Test
    void shouldThrowExceptionWhenPassengerNotFound() {
        // Given
        when(passengerRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Passenger not found with id: 999");
    }

    @Test
    void shouldDeletePassengerWhenExists() {
        // Given
        when(passengerRepository.existsById(1L)).thenReturn(true);

        // When
        service.deleteById(1L);

        // Then
        verify(passengerRepository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentPassenger() {
        // Given
        when(passengerRepository.existsById(999L)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.deleteById(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Passenger not found with id: 999");
    }
}
