package com.reservas.Reservaciones.mapper;

import com.reservas.Reservaciones.Dto.SeatInventoryDto;
import com.reservas.Reservaciones.Entities.SeatInventory;
import org.springframework.stereotype.Component;

@Component
public class SeatInventoryMapper {

    private final FlightMapper flightMapper;

    public SeatInventoryMapper(FlightMapper flightMapper) {
        this.flightMapper = flightMapper;
    }

    // DTO → Entity (para crear)
    public SeatInventory toEntity(SeatInventoryDto.SeatInventoryCreateRequest dto) {
        if (dto == null)
            return null;

        return SeatInventory.builder()
                .cabin(dto.cabin())
                .totalSeats(dto.totalSeats())
                .availableSeats(dto.availableSeats())
                .build();
    }

    // Entity → DTO (respuesta)
    public SeatInventoryDto.SeatInventoryResponse toResponse(SeatInventory entity) {
        if (entity == null)
            return null;

        return new SeatInventoryDto.SeatInventoryResponse(
                entity.getId(),
                entity.getCabin(),
                entity.getTotalSeats(),
                entity.getAvailableSeats(),
                flightMapper.toSummaryResponse(entity.getFlight()));
    }

    // Para actualizar entidad existente
    public void updateEntity(SeatInventory entity, SeatInventoryDto.SeatInventoryUpdateRequest dto) {
        if (entity == null || dto == null)
            return;

        entity.setCabin(dto.cabin());
        entity.setTotalSeats(dto.totalSeats());
        entity.setAvailableSeats(dto.availableSeats());
    }
}
