package com.reservas.Reservaciones.Service.implementations;

import com.reservas.Reservaciones.Dto.BookingItemDto;
import com.reservas.Reservaciones.Entities.BookingItem;
import com.reservas.Reservaciones.Entities.Cabin;
import com.reservas.Reservaciones.Repository.BookingItemRepository;
import com.reservas.Reservaciones.mapper.BookingItemMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingItemServiceImplTest {

    @Mock
    BookingItemRepository bookingItemRepository;

    @Mock
    BookingItemMapper bookingItemMapper;

    @InjectMocks
    BookingItemServiceImpl service;

    @Test
    void shouldCreateBookingItemAndReturnResponse() {
        // Given
        var req = new BookingItemDto.BookingItemCreateRequest(1L, Cabin.ECONOMY, 1);
        var bookingItemEntity = BookingItem.builder()
                .cabin(Cabin.ECONOMY)
                .segmentOrder(1)
                .price(BigDecimal.valueOf(150))
                .build();
        var expectedResponse = new BookingItemDto.BookingItemResponse(
                1L, Cabin.ECONOMY, BigDecimal.valueOf(150), 1, null);

        when(bookingItemMapper.toEntity(req)).thenReturn(bookingItemEntity);
        when(bookingItemRepository.save(any())).thenAnswer(inv -> {
            BookingItem bi = inv.getArgument(0);
            bi.setId(1L);
            return bi;
        });
        when(bookingItemMapper.toResponse(any())).thenReturn(expectedResponse);

        // When
        var result = service.create(req);

        // Then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.cabin()).isEqualTo(Cabin.ECONOMY);
        assertThat(result.price()).isEqualTo(BigDecimal.valueOf(150));
        assertThat(result.segmentOrder()).isEqualTo(1);
        verify(bookingItemRepository).save(any(BookingItem.class));
        verify(bookingItemMapper).toEntity(req);
        verify(bookingItemMapper).toResponse(any());
    }

    @Test
    void shouldUpdateBookingItem() {
        // Given
        var existingBookingItem = BookingItem.builder()
                .id(1L)
                .cabin(Cabin.ECONOMY)
                .price(BigDecimal.valueOf(100))
                .segmentOrder(1)
                .build();
        var updateReq = new BookingItemDto.BookingItemUpdateRequest(
                Cabin.BUSINESS, BigDecimal.valueOf(300), 2);
        var expectedResponse = new BookingItemDto.BookingItemResponse(
                1L, Cabin.BUSINESS, BigDecimal.valueOf(300), 2, null);

        when(bookingItemRepository.findById(1L)).thenReturn(Optional.of(existingBookingItem));
        when(bookingItemRepository.save(any())).thenReturn(existingBookingItem);
        when(bookingItemMapper.toResponse(any())).thenReturn(expectedResponse);

        // When
        var result = service.update(1L, updateReq);

        // Then
        assertThat(result.cabin()).isEqualTo(Cabin.BUSINESS);
        assertThat(result.price()).isEqualTo(BigDecimal.valueOf(300));
        assertThat(result.segmentOrder()).isEqualTo(2);
        verify(bookingItemMapper).updateEntity(existingBookingItem, updateReq);
        verify(bookingItemRepository).save(existingBookingItem);
    }

    @Test
    void shouldFindAllBookingItemsMapping() {
        // Given
        var bookingItems = List.of(
                BookingItem.builder().id(1L).cabin(Cabin.ECONOMY).segmentOrder(1).build(),
                BookingItem.builder().id(2L).cabin(Cabin.BUSINESS).segmentOrder(1).build());

        var responses = List.of(
                new BookingItemDto.BookingItemResponse(1L, Cabin.ECONOMY, BigDecimal.valueOf(100), 1, null),
                new BookingItemDto.BookingItemResponse(2L, Cabin.BUSINESS, BigDecimal.valueOf(300), 1, null));

        when(bookingItemRepository.findAll()).thenReturn(bookingItems);
        when(bookingItemMapper.toResponse(bookingItems.get(0))).thenReturn(responses.get(0));
        when(bookingItemMapper.toResponse(bookingItems.get(1))).thenReturn(responses.get(1));

        // When
        var result = service.findAll();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).extracting(BookingItemDto.BookingItemResponse::cabin)
                .containsExactly(Cabin.ECONOMY, Cabin.BUSINESS);
    }

    @Test
    void shouldFindBookingItemById() {
        // Given
        var bookingItem = BookingItem.builder()
                .id(1L)
                .cabin(Cabin.ECONOMY)
                .price(BigDecimal.valueOf(150))
                .segmentOrder(1)
                .build();
        var expectedResponse = new BookingItemDto.BookingItemResponse(
                1L, Cabin.ECONOMY, BigDecimal.valueOf(150), 1, null);

        when(bookingItemRepository.findById(1L)).thenReturn(Optional.of(bookingItem));
        when(bookingItemMapper.toResponse(bookingItem)).thenReturn(expectedResponse);

        // When
        var result = service.findById(1L);

        // Then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.cabin()).isEqualTo(Cabin.ECONOMY);
        verify(bookingItemRepository).findById(1L);
        verify(bookingItemMapper).toResponse(bookingItem);
    }

    @Test
    void shouldThrowExceptionWhenBookingItemNotFound() {
        // Given
        when(bookingItemRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("BookingItem not found with id: 999");
    }

    @Test
    void shouldDeleteBookingItemWhenExists() {
        // Given
        when(bookingItemRepository.existsById(1L)).thenReturn(true);

        // When
        service.deleteById(1L);

        // Then
        verify(bookingItemRepository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentBookingItem() {
        // Given
        when(bookingItemRepository.existsById(999L)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.deleteById(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("BookingItem not found with id: 999");
    }
}
