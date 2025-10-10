package com.reservas.Reservaciones.Dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;


public class BookingDto {


    public record BookingCreateRequest(
            @NotBlank(message = "Passenger email is required")
            @Email(message = "Passenger email should be valid")
            String passengerEmail,
            @Valid
            @NotEmpty(message = "Booking must have at least one item")
            List<BookingItemDto.BookingItemCreateRequest> items
    ) implements Serializable {
    }


    public record BookingUpdateRequest(
            @Valid
            @NotEmpty(message = "Booking must have at least one item")
            List<BookingItemDto.BookingItemCreateRequest> items
    ) implements Serializable {
    }


    public record BookingResponse(
            Long id,
            OffsetDateTime createdAt,
            PassengerDto.PassengerBasicResponse passenger,
            List<BookingItemDto.BookingItemResponse> items,
            BigDecimal totalAmount
    ) implements Serializable {
    }
}