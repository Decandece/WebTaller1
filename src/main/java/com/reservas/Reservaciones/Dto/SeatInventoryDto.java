package com.reservas.Reservaciones.Dto;

import com.reservas.Reservaciones.Entities.Cabin;
import java.io.Serializable;

public class SeatInventoryDto {

        public record SeatInventoryCreateRequest(
                        Cabin cabin,
                        Integer totalSeats,
                        Integer availableSeats,
                        Long flightId) implements Serializable {
        }

        public record SeatInventoryUpdateRequest(
                        Cabin cabin,
                        Integer totalSeats,
                        Integer availableSeats) implements Serializable {
        }

        public record SeatInventoryResponse(
                        Long id,
                        Cabin cabin,
                        Integer totalSeats,
                        Integer availableSeats,
                        FlightDto.FlightSummaryResponse flight) implements Serializable {
        }
}
