package com.reservas.Reservaciones.mapper;

import com.reservas.Reservaciones.Dto.BookingDto;
import com.reservas.Reservaciones.Dto.BookingItemDto;
import com.reservas.Reservaciones.Entities.Booking;
import com.reservas.Reservaciones.Entities.BookingItem;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class BookingMapper {

    private final PassengerMapper passengerMapper;
    private final BookingItemMapper bookingItemMapper;

    public BookingMapper(PassengerMapper passengerMapper,
            BookingItemMapper bookingItemMapper) {
        this.passengerMapper = passengerMapper;
        this.bookingItemMapper = bookingItemMapper;
    }

    // DTO → Entity (para crear - sin items ni passenger)
    public Booking toEntity(BookingDto.BookingCreateRequest dto) {
        if (dto == null)
            return null;

        return Booking.builder()
                .createdAt(OffsetDateTime.now())
                .build();
    }

    // Entity → DTO (respuesta completa)
    public BookingDto.BookingResponse toResponse(Booking entity) {
        if (entity == null)
            return null;

        List<BookingItemDto.BookingItemResponse> items = entity.getItems() != null ? entity.getItems().stream()
                .map(bookingItemMapper::toResponse)
                .collect(Collectors.toList()) : List.of();

        // Calcular total
        BigDecimal total = entity.getItems() != null ? entity.getItems().stream()
                .map(BookingItem::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO;

        return new BookingDto.BookingResponse(
                entity.getId(),
                entity.getCreatedAt(),
                passengerMapper.toBasicResponse(entity.getPassenger()),
                items,
                total);
    }

    // Para actualizar entidad existente
    public void updateEntity(Booking entity, BookingDto.BookingUpdateRequest dto) {
        if (entity == null || dto == null)
            return;

        // Nota: La actualización de items se maneja en el Service
        // porque requiere validaciones de vuelos y cálculo de precios
        // El BookingService debe limpiar items existentes y crear nuevos
    }

}
