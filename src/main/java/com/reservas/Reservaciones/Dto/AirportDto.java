package com.reservas.Reservaciones.Dto;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;


public class AirportDto {


    public record AirportCreateRequest(
            @NotBlank(message = "Airport code is required")
            String code, 
            @NotBlank(message = "Airport name is required")
            String name, 
            @NotBlank(message = "Airport city is required")
            String city
    ) implements Serializable {
    }

    public record AirportUpdateRequest(
            @NotBlank(message = "Airport code is required")
            String code, 
            @NotBlank(message = "Airport name is required")
            String name, 
            @NotBlank(message = "Airport city is required")
            String city
    ) implements Serializable {
    }


    public record AirportResponse(
            Long id, 
            String code, 
            String name, 
            String city
    ) implements Serializable {
    }
}
