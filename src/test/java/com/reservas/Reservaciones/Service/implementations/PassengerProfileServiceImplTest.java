package com.reservas.Reservaciones.Service.implementations;

import com.reservas.Reservaciones.Dto.PassengerProfileDto;
import com.reservas.Reservaciones.Entities.Passenger;
import com.reservas.Reservaciones.Entities.PassengerProfile;
import com.reservas.Reservaciones.Repository.PassengerProfileRepository;
import com.reservas.Reservaciones.Repository.PassengerRepository;
import com.reservas.Reservaciones.mapper.PassengerProfileMapper;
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
class PassengerProfileServiceImplTest {

    @Mock
    PassengerProfileRepository passengerProfileRepository;

    @Mock
    PassengerRepository passengerRepository;

    @Mock
    PassengerProfileMapper passengerProfileMapper;

    @InjectMocks
    PassengerProfileServiceImpl service;

    @Test
    void shouldCreatePassengerProfileAndReturnResponse() {
        // Given
        var req = new PassengerProfileDto.PassengerProfileCreateRequest("+57", "300123456");
        var profileEntity = PassengerProfile.builder()
                .phone("+57")
                .countryCode("300123456")
                .build();
        var expectedResponse = new PassengerProfileDto.PassengerProfileResponse(
                1L, "+57", "300123456");

        when(passengerProfileMapper.toEntity(req)).thenReturn(profileEntity);
        when(passengerProfileRepository.save(any())).thenAnswer(inv -> {
            PassengerProfile p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });
        when(passengerProfileMapper.toResponse(any())).thenReturn(expectedResponse);

        // When
        var result = service.create(req);

        // Then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.phone()).isEqualTo("+57");
        assertThat(result.countryCode()).isEqualTo("300123456");
        verify(passengerProfileRepository).save(any(PassengerProfile.class));
        verify(passengerProfileMapper).toEntity(req);
        verify(passengerProfileMapper).toResponse(any());
    }

    @Test
    void shouldUpdatePassengerProfile() {
        // Given
        var existingProfile = PassengerProfile.builder()
                .id(1L)
                .phone("old")
                .countryCode("old")
                .build();
        var updateReq = new PassengerProfileDto.PassengerProfileUpdateRequest("+1", "555123456");
        var expectedResponse = new PassengerProfileDto.PassengerProfileResponse(
                1L, "+1", "555123456");

        when(passengerProfileRepository.findById(1L)).thenReturn(Optional.of(existingProfile));
        when(passengerProfileRepository.save(any())).thenReturn(existingProfile);
        when(passengerProfileMapper.toResponse(any())).thenReturn(expectedResponse);

        // When
        var result = service.update(1L, updateReq);

        // Then
        assertThat(result.phone()).isEqualTo("+1");
        assertThat(result.countryCode()).isEqualTo("555123456");
        verify(passengerProfileMapper).updateEntity(existingProfile, updateReq);
        verify(passengerProfileRepository).save(existingProfile);
    }

    @Test
    void shouldFindAllPassengerProfilesMapping() {
        // Given
        var profiles = List.of(
                PassengerProfile.builder().id(1L).phone("+57").countryCode("300123456").build(),
                PassengerProfile.builder().id(2L).phone("+1").countryCode("555123456").build(),
                PassengerProfile.builder().id(3L).phone("+34").countryCode("600123456").build());

        var responses = List.of(
                new PassengerProfileDto.PassengerProfileResponse(1L, "+57", "300123456"),
                new PassengerProfileDto.PassengerProfileResponse(2L, "+1", "555123456"),
                new PassengerProfileDto.PassengerProfileResponse(3L, "+34", "600123456"));

        when(passengerProfileRepository.findAll()).thenReturn(profiles);
        when(passengerProfileMapper.toResponse(profiles.get(0))).thenReturn(responses.get(0));
        when(passengerProfileMapper.toResponse(profiles.get(1))).thenReturn(responses.get(1));
        when(passengerProfileMapper.toResponse(profiles.get(2))).thenReturn(responses.get(2));

        // When
        var result = service.findAll();

        // Then
        assertThat(result).hasSize(3);
        assertThat(result).extracting(PassengerProfileDto.PassengerProfileResponse::phone)
                .containsExactly("+57", "+1", "+34");
        assertThat(result).extracting(PassengerProfileDto.PassengerProfileResponse::countryCode)
                .containsExactly("300123456", "555123456", "600123456");
    }

    @Test
    void shouldFindPassengerProfileById() {
        // Given
        var profile = PassengerProfile.builder()
                .id(1L)
                .phone("+57")
                .countryCode("300123456")
                .build();
        var expectedResponse = new PassengerProfileDto.PassengerProfileResponse(
                1L, "+57", "300123456");

        when(passengerProfileRepository.findById(1L)).thenReturn(Optional.of(profile));
        when(passengerProfileMapper.toResponse(profile)).thenReturn(expectedResponse);

        // When
        var result = service.findById(1L);

        // Then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.phone()).isEqualTo("+57");
        assertThat(result.countryCode()).isEqualTo("300123456");
        verify(passengerProfileRepository).findById(1L);
        verify(passengerProfileMapper).toResponse(profile);
    }

    @Test
    void shouldThrowExceptionWhenPassengerProfileNotFound() {
        // Given
        when(passengerProfileRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("PassengerProfile not found with id: 999");
    }

    @Test
    void shouldDeleteProfileWithoutAssociatedPassenger() {
        // Given
        var orphanProfile = PassengerProfile.builder()
                .id(1L)
                .phone("+57")
                .countryCode("300123456")
                .passenger(null) // Sin pasajero asociado
                .build();

        when(passengerProfileRepository.existsById(1L)).thenReturn(true);
        when(passengerProfileRepository.findById(1L)).thenReturn(Optional.of(orphanProfile));

        // When
        service.deleteById(1L);

        // Then
        verify(passengerProfileRepository).deleteById(1L);
        verify(passengerRepository, never()).save(any()); // No debería guardar passenger
    }

    @Test
    void shouldDeleteProfileAndDisassociateFromPassenger() {
        // Given
        var passenger = Passenger.builder()
                .id(5L)
                .fullName("Ana García")
                .email("ana@email.com")
                .build();
        var profile = PassengerProfile.builder()
                .id(1L)
                .phone("+57")
                .countryCode("300123456")
                .passenger(passenger) // Con pasajero asociado
                .build();

        // Configurar la relación bidireccional
        passenger.setProfile(profile);

        when(passengerProfileRepository.existsById(1L)).thenReturn(true);
        when(passengerProfileRepository.findById(1L)).thenReturn(Optional.of(profile));

        // When
        service.deleteById(1L);

        // Then
        verify(passengerRepository).save(passenger); // Debería guardar passenger con profile=null
        verify(passengerProfileRepository).deleteById(1L);
        // Verificar que se desasocio el perfil
        assertThat(passenger.getProfile()).isNull();
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentProfile() {
        // Given
        when(passengerProfileRepository.existsById(999L)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.deleteById(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("PassengerProfile not found with id: 999");
    }

    @Test
    void shouldHandleNullProfileWhenDeletingNonExistentRecord() {
        // Given
        when(passengerProfileRepository.existsById(1L)).thenReturn(true);
        when(passengerProfileRepository.findById(1L)).thenReturn(Optional.empty());

        // When
        service.deleteById(1L);

        // Then
        verify(passengerProfileRepository).deleteById(1L);
        verify(passengerRepository, never()).save(any());
    }
}
