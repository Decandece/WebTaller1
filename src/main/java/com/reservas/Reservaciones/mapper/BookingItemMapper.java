package com.reservas.Reservaciones.mapper;

import com.reservas.Reservaciones.Dto.BookingItemDto;
import com.reservas.Reservaciones.Entities.BookingItem;
import org.springframework.stereotype.Component;

@Component
public class BookingItemMapper {

    private final FlightMapper flightMapper;

    public BookingItemMapper(FlightMapper flightMapper) {
        this.flightMapper = flightMapper;
    }

    // DTO → Entity (para crear)
    public BookingItem toEntity(BookingItemDto.BookingItemCreateRequest dto) {
        if (dto == null)
            return null;

        return BookingItem.builder()
                .cabin(dto.cabin())
                .segmentOrder(dto.segmentOrder())
                // price se calcula en el service según flight y cabin
                // booking y flight se setean en el service
                .build();
    }

    // Entity → DTO (respuesta)
    public BookingItemDto.BookingItemResponse toResponse(BookingItem entity) {
        if (entity == null)
            return null;

        return new BookingItemDto.BookingItemResponse(
                entity.getId(),
                entity.getCabin(),
                entity.getPrice(),
                entity.getSegmentOrder(),
                flightMapper.toSummaryResponse(entity.getFlight()));
    }

    // Para actualizar entidad existente
    public void updateEntity(BookingItem entity, BookingItemDto.BookingItemUpdateRequest dto) {
        if (entity == null || dto == null)
            return;

        entity.setCabin(dto.cabin());
        entity.setPrice(dto.price());
        entity.setSegmentOrder(dto.segmentOrder());
        // No actualizamos booking ni flight ya que no deben cambiar
    }
}
