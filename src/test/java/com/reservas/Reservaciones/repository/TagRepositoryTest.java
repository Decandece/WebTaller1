package com.reservas.Reservaciones.repository;

import com.reservas.Reservaciones.Entities.Tag;
import com.reservas.Reservaciones.Repository.TagRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("TagRepository Integration Tests")
class TagRepositoryTest extends BaseRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TagRepository tagRepository;

    private Tag promoTag;
    private Tag ecoTag;
    private Tag redEyeTag;

    @BeforeEach
    void setUp() {
        entityManager.clear();

        // Crear tags
        promoTag = Tag.builder()
                .name("promo")
                .build();

        ecoTag = Tag.builder()
                .name("eco")
                .build();

        redEyeTag = Tag.builder()
                .name("red-eye")
                .build();

        entityManager.persistAndFlush(promoTag);
        entityManager.persistAndFlush(ecoTag);
        entityManager.persistAndFlush(redEyeTag);
    }

    @Test
    @DisplayName("Debe encontrar tag por nombre")
    void shouldFindTagByName() {
        // When
        Optional<Tag> result = tagRepository.findByName("promo");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("promo");
    }

    @Test
    @DisplayName("Debe retornar empty para nombre inexistente")
    void shouldReturnEmptyForNonExistentName() {
        // When
        Optional<Tag> result = tagRepository.findByName("noexiste");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Debe ser case sensitive para el nombre")
    void shouldBeCaseSensitiveForName() {
        // When
        Optional<Tag> result = tagRepository.findByName("PROMO");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Debe encontrar tags por lista de nombres")
    void shouldFindTagsByNameList() {
        // Given
        List<String> names = List.of("promo", "eco");

        // When
        List<Tag> result = tagRepository.findByNameIn(names);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(Tag::getName)
                .containsExactlyInAnyOrder("promo", "eco");
    }

    @Test
    @DisplayName("Debe encontrar solo tags existentes de la lista")
    void shouldFindOnlyExistingTagsFromList() {
        // Given
        List<String> names = List.of("promo", "noexiste", "eco", "tampoco");

        // When
        List<Tag> result = tagRepository.findByNameIn(names);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(Tag::getName)
                .containsExactlyInAnyOrder("promo", "eco");
    }

    @Test
    @DisplayName("Debe retornar lista vacía para nombres inexistentes")
    void shouldReturnEmptyListForNonExistentNames() {
        // Given
        List<String> names = List.of("noexiste", "tampoco");

        // When
        List<Tag> result = tagRepository.findByNameIn(names);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Debe retornar lista vacía para lista vacía de nombres")
    void shouldReturnEmptyListForEmptyNameList() {
        // Given
        List<String> names = List.of();

        // When
        List<Tag> result = tagRepository.findByNameIn(names);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Debe encontrar tag con guión en el nombre")
    void shouldFindTagWithHyphenInName() {
        // When
        Optional<Tag> result = tagRepository.findByName("red-eye");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("red-eye");
    }
}

