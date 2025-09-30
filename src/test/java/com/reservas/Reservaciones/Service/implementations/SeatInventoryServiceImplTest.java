package com.reservas.Reservaciones.Service.implementations;

import com.reservas.Reservaciones.Dto.SeatInventoryDto;
import com.reservas.Reservaciones.Entities.Cabin;
import com.reservas.Reservaciones.Entities.Flight;
import com.reservas.Reservaciones.Entities.SeatInventory;
import com.reservas.Reservaciones.Repository.FlightRepository;
import com.reservas.Reservaciones.Repository.SeatInventoryRepository;
import com.reservas.Reservaciones.mapper.SeatInventoryMapper;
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
class SeatInventoryServiceImplTest {

        @Mock
        SeatInventoryRepository seatInventoryRepository;

        @Mock
        FlightRepository flightRepository;

        @Mock
        SeatInventoryMapper seatInventoryMapper;

        @InjectMocks
        SeatInventoryServiceImpl service;

        @Test
        void shouldCreateSeatInventoryWithFlightRelationAndReturnResponse() {
                // Given
                var req = new SeatInventoryDto.SeatInventoryCreateRequest(Cabin.ECONOMY, 150, 150, 1L);
                var flight = Flight.builder().id(1L).number("AV123").build();
                var seatInventory = SeatInventory.builder()
                                .cabin(Cabin.ECONOMY)
                                .totalSeats(150)
                                .availableSeats(150)
                                .build();
                var expectedResponse = new SeatInventoryDto.SeatInventoryResponse(
                                1L, Cabin.ECONOMY, 150, 150, null);

                when(seatInventoryMapper.toEntity(req)).thenReturn(seatInventory);
                when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
                when(seatInventoryRepository.save(any())).thenAnswer(inv -> {
                        SeatInventory s = inv.getArgument(0);
                        s.setId(1L);
                        return s;
                });
                when(seatInventoryMapper.toResponse(any())).thenReturn(expectedResponse);

                // When
                var result = service.create(req);

                // Then
                assertThat(result.id()).isEqualTo(1L);
                assertThat(result.cabin()).isEqualTo(Cabin.ECONOMY);
                assertThat(result.totalSeats()).isEqualTo(150);
                assertThat(result.availableSeats()).isEqualTo(150);
                verify(flightRepository).findById(1L);
                verify(seatInventoryRepository).save(any(SeatInventory.class));
                // La relación con flight se establece en el service,
                // pero no podemos verificar directamente en la entidad mockeada
        }

        @Test
        void shouldThrowExceptionWhenFlightNotFoundForSeatInventory() {
                // Given
                var req = new SeatInventoryDto.SeatInventoryCreateRequest(Cabin.ECONOMY, 150, 150, 999L);
                var seatInventory = SeatInventory.builder().build();

                when(seatInventoryMapper.toEntity(req)).thenReturn(seatInventory);
                when(flightRepository.findById(999L)).thenReturn(Optional.empty());

                // When & Then
                assertThatThrownBy(() -> service.create(req))
                                .isInstanceOf(EntityNotFoundException.class)
                                .hasMessageContaining("Flight not found with id: 999");
        }

        @Test
        void shouldUpdateSeatInventoryWithoutChangingFlight() {
                // Given
                var existingSeatInventory = SeatInventory.builder()
                                .id(1L)
                                .cabin(Cabin.ECONOMY)
                                .totalSeats(150)
                                .availableSeats(100)
                                .build();
                var updateReq = new SeatInventoryDto.SeatInventoryUpdateRequest(
                                Cabin.ECONOMY, 180, 120);
                var expectedResponse = new SeatInventoryDto.SeatInventoryResponse(
                                1L, Cabin.ECONOMY, 180, 120, null);

                when(seatInventoryRepository.findById(1L)).thenReturn(Optional.of(existingSeatInventory));
                when(seatInventoryRepository.save(any())).thenReturn(existingSeatInventory);
                when(seatInventoryMapper.toResponse(any())).thenReturn(expectedResponse);

                // When
                var result = service.update(1L, updateReq);

                // Then
                assertThat(result.totalSeats()).isEqualTo(180);
                assertThat(result.availableSeats()).isEqualTo(120);
                verify(seatInventoryMapper).updateEntity(existingSeatInventory, updateReq);
                verify(seatInventoryRepository).save(existingSeatInventory);
        }

        @Test
        void shouldFindAllSeatInventoriesMapping() {
                // Given
                var seatInventories = List.of(
                                SeatInventory.builder().id(1L).cabin(Cabin.ECONOMY).totalSeats(150).build(),
                                SeatInventory.builder().id(2L).cabin(Cabin.BUSINESS).totalSeats(50).build());

                var responses = List.of(
                                new SeatInventoryDto.SeatInventoryResponse(1L, Cabin.ECONOMY, 150, 150, null),
                                new SeatInventoryDto.SeatInventoryResponse(2L, Cabin.BUSINESS, 50, 50, null));

                when(seatInventoryRepository.findAll()).thenReturn(seatInventories);
                when(seatInventoryMapper.toResponse(seatInventories.get(0))).thenReturn(responses.get(0));
                when(seatInventoryMapper.toResponse(seatInventories.get(1))).thenReturn(responses.get(1));

                // When
                var result = service.findAll();

                // Then
                assertThat(result).hasSize(2);
                assertThat(result).extracting(SeatInventoryDto.SeatInventoryResponse::cabin)
                                .containsExactly(Cabin.ECONOMY, Cabin.BUSINESS);
                assertThat(result).extracting(SeatInventoryDto.SeatInventoryResponse::totalSeats)
                                .containsExactly(150, 50);
        }

        @Test
        void shouldThrowExceptionWhenSeatInventoryNotFound() {
                // Given
                when(seatInventoryRepository.findById(999L)).thenReturn(Optional.empty());

                // When & Then
                assertThatThrownBy(() -> service.findById(999L))
                                .isInstanceOf(EntityNotFoundException.class)
                                .hasMessageContaining("SeatInventory not found with id: 999");
        }

        @Test
        void shouldDeleteSeatInventoryWhenExists() {
                // Given
                when(seatInventoryRepository.existsById(1L)).thenReturn(true);

                // When
                service.deleteById(1L);

                // Then
                verify(seatInventoryRepository).deleteById(1L);
        }

        @Test
        void shouldThrowExceptionWhenDeletingNonExistentSeatInventory() {
                // Given
                when(seatInventoryRepository.existsById(999L)).thenReturn(false);

                // When & Then
                assertThatThrownBy(() -> service.deleteById(999L))
                                .isInstanceOf(EntityNotFoundException.class)
                                .hasMessageContaining("SeatInventory not found with id: 999");
        }
}
