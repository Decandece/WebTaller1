package com.reservas.Reservaciones.Dto;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;


public class AirlineDto {
    

    public record AirlineCreateRequest(
            @NotBlank(message = "Airline code is required")
            String code, 
            @NotBlank(message = "Airline name is required")
            String name
    ) implements Serializable {
    }


    public record AirlineUpdateRequest(
            @NotBlank(message = "Airline code is required")
            String code, 
            @NotBlank(message = "Airline name is required")
            String name
    ) implements Serializable {
    }


    public record AirlineResponse(
            Long id, 
            String code, 
            String name
    ) implements Serializable {
    }
}