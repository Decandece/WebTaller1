package com.reservas.Reservaciones.Dto;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Set;


public class TagDto {


    public record TagCreateRequest(
            @NotBlank(message = "Tag name is required")
            String name
    ) implements Serializable {
    }


    public record TagUpdateRequest(
            @NotBlank(message = "Tag name is required")
            String name
    ) implements Serializable {
    }


    public record TagResponse(
            Long id,
            String name,
            Set<FlightDto.FlightSummaryResponse> flights
    ) implements Serializable {
    }


    public record TagBasicResponse(
            Long id,
            String name
    ) implements Serializable {
    }
}
