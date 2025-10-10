package com.reservas.Reservaciones.Dto;

import com.reservas.Reservaciones.Entities.Cabin;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;


public class BookingItemDto {


    public record BookingItemCreateRequest(
            @NotNull(message = "Flight ID is required")
            Long flightId,
            @NotNull(message = "Cabin is required")
            Cabin cabin,
            @NotNull(message = "Segment order is required")
            Integer segmentOrder
    ) implements Serializable {
    }


    public record BookingItemUpdateRequest(
            @NotNull(message = "Cabin is required")
            Cabin cabin,
            @NotNull(message = "Price is required")
            BigDecimal price,
            @NotNull(message = "Segment order is required")
            Integer segmentOrder
    ) implements Serializable {
    }


    public record BookingItemResponse(
            Long id,
            Cabin cabin,
            BigDecimal price,
            Integer segmentOrder,
            FlightDto.FlightSummaryResponse flight
    ) implements Serializable {
    }
}
