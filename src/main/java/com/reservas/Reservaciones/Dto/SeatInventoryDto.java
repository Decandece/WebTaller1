package com.reservas.Reservaciones.Dto;

import com.reservas.Reservaciones.Entities.Cabin;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;


public class SeatInventoryDto {


    public record SeatInventoryCreateRequest(
            @NotNull(message = "Cabin is required")
            Cabin cabin,
            @NotNull(message = "Total seats is required")
            Integer totalSeats,
            @NotNull(message = "Available seats is required")
            Integer availableSeats,
            @NotNull(message = "Flight ID is required")
            Long flightId
    ) implements Serializable {
    }


    public record SeatInventoryUpdateRequest(
            @NotNull(message = "Cabin is required")
            Cabin cabin,
            @NotNull(message = "Total seats is required")
            Integer totalSeats,
            @NotNull(message = "Available seats is required")
            Integer availableSeats
    ) implements Serializable {
    }


    public record SeatInventoryResponse(
            Long id,
            Cabin cabin,
            Integer totalSeats,
            Integer availableSeats,
            FlightDto.FlightSummaryResponse flight
    ) implements Serializable {
    }
}
