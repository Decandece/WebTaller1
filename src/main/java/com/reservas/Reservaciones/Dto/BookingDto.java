package com.reservas.Reservaciones.Dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public class BookingDto {

        // DTO para crear una nueva reserva
        public record BookingCreateRequest(String passengerEmail,
                        List<BookingItemDto.BookingItemCreateRequest> items) implements Serializable {
        }

        // DTO para actualizar una reserva
        public record BookingUpdateRequest(
                        List<BookingItemDto.BookingItemCreateRequest> items) implements Serializable {
        }

        // DTO para respuesta completa de reserva
        public record BookingResponse(
                        Long id,
                        OffsetDateTime createdAt,
                        PassengerDto.PassengerBasicResponse passenger,
                        List<BookingItemDto.BookingItemResponse> items,
                        BigDecimal totalAmount) implements Serializable {
        }

}