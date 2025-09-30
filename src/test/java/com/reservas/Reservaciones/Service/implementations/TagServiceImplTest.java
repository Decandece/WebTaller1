package com.reservas.Reservaciones.Service.implementations;

import com.reservas.Reservaciones.Dto.TagDto;
import com.reservas.Reservaciones.Entities.Tag;
import com.reservas.Reservaciones.Repository.TagRepository;
import com.reservas.Reservaciones.mapper.TagMapper;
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
class TagServiceImplTest {

    @Mock
    TagRepository tagRepository;

    @Mock
    TagMapper tagMapper;

    @InjectMocks
    TagServiceImpl service;

    @Test
    void shouldCreateTagAndReturnResponse() {
        // Given
        var req = new TagDto.TagCreateRequest("Internacional");
        var tagEntity = Tag.builder().name("Internacional").build();
        var expectedResponse = new TagDto.TagResponse(1L, "Internacional", null);

        when(tagMapper.toEntity(req)).thenReturn(tagEntity);
        when(tagRepository.save(any())).thenAnswer(inv -> {
            Tag t = inv.getArgument(0);
            t.setId(1L);
            return t;
        });
        when(tagMapper.toResponse(any())).thenReturn(expectedResponse);

        // When
        var result = service.create(req);

        // Then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Internacional");
        verify(tagRepository).save(any(Tag.class));
        verify(tagMapper).toEntity(req);
        verify(tagMapper).toResponse(any());
    }

    @Test
    void shouldUpdateTag() {
        // Given
        var existingTag = Tag.builder()
                .id(1L)
                .name("Old Name")
                .build();
        var updateReq = new TagDto.TagUpdateRequest("New Name");
        var expectedResponse = new TagDto.TagResponse(1L, "New Name", null);

        when(tagRepository.findById(1L)).thenReturn(Optional.of(existingTag));
        when(tagRepository.save(any())).thenReturn(existingTag);
        when(tagMapper.toResponse(any())).thenReturn(expectedResponse);

        // When
        var result = service.update(1L, updateReq);

        // Then
        assertThat(result.name()).isEqualTo("New Name");
        verify(tagMapper).updateEntity(existingTag, updateReq);
        verify(tagRepository).save(existingTag);
    }

    @Test
    void shouldFindAllTagsMapping() {
        // Given
        var tags = List.of(
                Tag.builder().id(1L).name("Internacional").build(),
                Tag.builder().id(2L).name("Nacional").build(),
                Tag.builder().id(3L).name("Regional").build());

        var responses = List.of(
                new TagDto.TagResponse(1L, "Internacional", null),
                new TagDto.TagResponse(2L, "Nacional", null),
                new TagDto.TagResponse(3L, "Regional", null));

        when(tagRepository.findAll()).thenReturn(tags);
        when(tagMapper.toResponse(tags.get(0))).thenReturn(responses.get(0));
        when(tagMapper.toResponse(tags.get(1))).thenReturn(responses.get(1));
        when(tagMapper.toResponse(tags.get(2))).thenReturn(responses.get(2));

        // When
        var result = service.findAll();

        // Then
        assertThat(result).hasSize(3);
        assertThat(result).extracting(TagDto.TagResponse::name)
                .containsExactly("Internacional", "Nacional", "Regional");
    }

    @Test
    void shouldFindTagById() {
        // Given
        var tag = Tag.builder().id(1L).name("Internacional").build();
        var expectedResponse = new TagDto.TagResponse(1L, "Internacional", null);

        when(tagRepository.findById(1L)).thenReturn(Optional.of(tag));
        when(tagMapper.toResponse(tag)).thenReturn(expectedResponse);

        // When
        var result = service.findById(1L);

        // Then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Internacional");
        verify(tagRepository).findById(1L);
        verify(tagMapper).toResponse(tag);
    }

    @Test
    void shouldThrowExceptionWhenTagNotFound() {
        // Given
        when(tagRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Tag not found with id: 999");
    }

    @Test
    void shouldDeleteTagWhenExists() {
        // Given
        when(tagRepository.existsById(1L)).thenReturn(true);

        // When
        service.deleteById(1L);

        // Then
        verify(tagRepository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentTag() {
        // Given
        when(tagRepository.existsById(999L)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.deleteById(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Tag not found with id: 999");
    }
}
