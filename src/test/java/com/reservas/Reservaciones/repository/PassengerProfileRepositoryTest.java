package com.reservas.Reservaciones.repository;

import com.reservas.Reservaciones.Entities.PassengerProfile;
import com.reservas.Reservaciones.Repository.PassengerProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PassengerProfileRepository Integration Tests")
class PassengerProfileRepositoryTest extends BaseRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PassengerProfileRepository passengerProfileRepository;

    @BeforeEach
    void setUp() {
        entityManager.clear();
    }

    @Test
    @DisplayName("Debe guardar y recuperar perfil de pasajero")
    void shouldSaveAndRetrievePassengerProfile() {
        // Given
        PassengerProfile profile = PassengerProfile.builder()
                .phone("3001234567")
                .countryCode("+57")
                .build();

        // When
        PassengerProfile saved = passengerProfileRepository.save(profile);

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getPhone()).isEqualTo("3001234567");
        assertThat(saved.getCountryCode()).isEqualTo("+57");

        // Verificar persistencia
        entityManager.flush();
        entityManager.clear();

        Optional<PassengerProfile> found = passengerProfileRepository.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getPhone()).isEqualTo("3001234567");
        assertThat(found.get().getCountryCode()).isEqualTo("+57");
    }

    @Test
    @DisplayName("Debe actualizar perfil existente")
    void shouldUpdateExistingProfile() {
        // Given
        PassengerProfile profile = PassengerProfile.builder()
                .phone("3001234567")
                .countryCode("+57")
                .build();
        PassengerProfile saved = passengerProfileRepository.save(profile);

        // When
        saved.setPhone("3007654321");
        saved.setCountryCode("+1");
        PassengerProfile updated = passengerProfileRepository.save(saved);

        // Then
        assertThat(updated.getId()).isEqualTo(saved.getId());
        assertThat(updated.getPhone()).isEqualTo("3007654321");
        assertThat(updated.getCountryCode()).isEqualTo("+1");

        // Verificar en base de datos
        entityManager.flush();
        entityManager.clear();

        Optional<PassengerProfile> found = passengerProfileRepository.findById(updated.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getPhone()).isEqualTo("3007654321");
        assertThat(found.get().getCountryCode()).isEqualTo("+1");
    }

    @Test
    @DisplayName("Debe eliminar perfil existente")
    void shouldDeleteExistingProfile() {
        // Given
        PassengerProfile profile = PassengerProfile.builder()
                .phone("3001234567")
                .countryCode("+57")
                .build();
        PassengerProfile saved = passengerProfileRepository.save(profile);
        Long profileId = saved.getId();

        // When
        passengerProfileRepository.delete(saved);

        // Then
        entityManager.flush();
        Optional<PassengerProfile> found = passengerProfileRepository.findById(profileId);
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Debe retornar empty para ID inexistente")
    void shouldReturnEmptyForNonExistentId() {
        // When
        Optional<PassengerProfile> result = passengerProfileRepository.findById(999L);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Debe contar todos los perfiles")
    void shouldCountAllProfiles() {
        // Given
        PassengerProfile profile1 = PassengerProfile.builder()
                .phone("3001234567")
                .countryCode("+57")
                .build();

        PassengerProfile profile2 = PassengerProfile.builder()
                .phone("3007654321")
                .countryCode("+1")
                .build();

        passengerProfileRepository.save(profile1);
        passengerProfileRepository.save(profile2);

        // When
        long count = passengerProfileRepository.count();

        // Then
        assertThat(count).isEqualTo(2);
    }

    @Test
    @DisplayName("Debe verificar existencia por ID")
    void shouldCheckExistenceById() {
        // Given
        PassengerProfile profile = PassengerProfile.builder()
                .phone("3001234567")
                .countryCode("+57")
                .build();
        PassengerProfile saved = passengerProfileRepository.save(profile);

        // When & Then
        assertThat(passengerProfileRepository.existsById(saved.getId())).isTrue();
        assertThat(passengerProfileRepository.existsById(999L)).isFalse();
    }
}

