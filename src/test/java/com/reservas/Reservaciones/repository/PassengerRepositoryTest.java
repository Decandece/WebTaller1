package com.reservas.Reservaciones.repository;

import com.reservas.Reservaciones.Entities.Passenger;
import com.reservas.Reservaciones.Entities.PassengerProfile;
import com.reservas.Reservaciones.Repository.PassengerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PassengerRepository Integration Tests")
class PassengerRepositoryTest extends BaseRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PassengerRepository passengerRepository;

    private Passenger passenger1;
    private Passenger passenger2;
    private PassengerProfile profile1;

    @BeforeEach
    void setUp() {
        entityManager.clear();

        // Crear perfil
        profile1 = PassengerProfile.builder()
                .phone("3001234567")
                .countryCode("+57")
                .build();
        entityManager.persistAndFlush(profile1);

        // Crear pasajeros
        passenger1 = Passenger.builder()
                .fullName("Juan Pérez")
                .email("juan.perez@example.com")
                .profile(profile1)
                .build();

        passenger2 = Passenger.builder()
                .fullName("María García")
                .email("MARIA.GARCIA@EXAMPLE.COM")
                .build();

        entityManager.persistAndFlush(passenger1);
        entityManager.persistAndFlush(passenger2);
    }

    @Test
    @DisplayName("Debe encontrar pasajero por email ignorando caso")
    void shouldFindPassengerByEmailIgnoreCase() {
        // When
        Optional<Passenger> result = passengerRepository.findByEmailIgnoreCase("JUAN.PEREZ@EXAMPLE.COM");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getFullName()).isEqualTo("Juan Pérez");
        assertThat(result.get().getEmail()).isEqualTo("juan.perez@example.com");
    }

    @Test
    @DisplayName("Debe encontrar pasajero por email en minúsculas")
    void shouldFindPassengerByEmailInLowercase() {
        // When
        Optional<Passenger> result = passengerRepository.findByEmailIgnoreCase("maria.garcia@example.com");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getFullName()).isEqualTo("María García");
        assertThat(result.get().getEmail()).isEqualTo("MARIA.GARCIA@EXAMPLE.COM");
    }

    @Test
    @DisplayName("Debe retornar empty cuando email no existe")
    void shouldReturnEmptyWhenEmailNotExists() {
        // When
        Optional<Passenger> result = passengerRepository.findByEmailIgnoreCase("noexiste@example.com");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Debe encontrar pasajero con perfil precargado")
    void shouldFindPassengerWithProfilePreloaded() {
        // When
        Optional<Passenger> result = passengerRepository.findByEmailIgnoreCaseWithProfile("juan.perez@example.com");

        // Then
        assertThat(result).isPresent();
        
        Passenger passenger = result.get();
        assertThat(passenger.getFullName()).isEqualTo("Juan Pérez");
        
        // Verificar que el perfil está precargado
        assertThat(passenger.getProfile()).isNotNull();
        assertThat(passenger.getProfile().getPhone()).isEqualTo("3001234567");
        assertThat(passenger.getProfile().getCountryCode()).isEqualTo("+57");
    }

    @Test
    @DisplayName("Debe encontrar pasajero sin perfil usando método con perfil")
    void shouldFindPassengerWithoutProfileUsingProfileMethod() {
        // When
        Optional<Passenger> result = passengerRepository.findByEmailIgnoreCaseWithProfile("MARIA.GARCIA@EXAMPLE.COM");

        // Then
        assertThat(result).isPresent();
        
        Passenger passenger = result.get();
        assertThat(passenger.getFullName()).isEqualTo("María García");
        assertThat(passenger.getProfile()).isNull();
    }

    @Test
    @DisplayName("Debe retornar empty con método de perfil cuando email no existe")
    void shouldReturnEmptyWithProfileMethodWhenEmailNotExists() {
        // When
        Optional<Passenger> result = passengerRepository.findByEmailIgnoreCaseWithProfile("noexiste@example.com");

        // Then
        assertThat(result).isEmpty();
    }
}

