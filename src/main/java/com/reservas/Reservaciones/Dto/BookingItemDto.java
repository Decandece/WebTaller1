package com.reservas.Reservaciones.Dto;

import com.reservas.Reservaciones.Entities.Cabin;
import java.io.Serializable;
import java.math.BigDecimal;

public class BookingItemDto {

        public record BookingItemCreateRequest(
                        Long flightId,
                        Cabin cabin,
                        Integer segmentOrder) implements Serializable {
        }

        public record BookingItemUpdateRequest(
                        Cabin cabin,
                        BigDecimal price,
                        Integer segmentOrder) implements Serializable {
        }

        public record BookingItemResponse(
                        Long id,
                        Cabin cabin,
                        BigDecimal price,
                        Integer segmentOrder,
                        FlightDto.FlightSummaryResponse flight) implements Serializable {
        }
}
