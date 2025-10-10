package com.reservas.Reservaciones.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.Set;


public class FlightDto {


    public record FlightCreateRequest(
            @NotBlank(message = "Flight number is required")
            String number,
            @NotNull(message = "Departure time is required")
            OffsetDateTime departureTime,
            @NotNull(message = "Arrival time is required")
            OffsetDateTime arrivalTime,
            @NotNull(message = "Airline ID is required")
            Long airlineId,
            @NotNull(message = "Origin airport ID is required")
            Long originAirportId,
            @NotNull(message = "Destination airport ID is required")
            Long destinationAirportId,
            Set<Long> tagIds
    ) implements Serializable {
    }

    public record FlightUpdateRequest(
            @NotBlank(message = "Flight number is required")
            String number,
            @NotNull(message = "Departure time is required")
            OffsetDateTime departureTime,
            @NotNull(message = "Arrival time is required")
            OffsetDateTime arrivalTime,
            @NotNull(message = "Airline ID is required")
            Long airlineId,
            @NotNull(message = "Origin airport ID is required")
            Long originAirportId,
            @NotNull(message = "Destination airport ID is required")
            Long destinationAirportId,
            Set<Long> tagIds
    ) implements Serializable {
    }


    public record FlightResponse(
            Long id,
            String number,
            OffsetDateTime departureTime,
            OffsetDateTime arrivalTime,
            AirlineDto.AirlineResponse airline,
            AirportDto.AirportResponse origin,
            AirportDto.AirportResponse destination,
            Set<TagDto.TagBasicResponse> tags
    ) implements Serializable {
    }


    public record FlightSummaryResponse(
            Long id,
            String number,
            OffsetDateTime departureTime,
            OffsetDateTime arrivalTime,
            String airlineCode,
            String originCode,
            String destinationCode
    ) implements Serializable {
    }
}
