package com.reservas.Reservaciones.Dto;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;


public class PassengerProfileDto {


    public record PassengerProfileCreateRequest(
            @NotBlank(message = "Phone is required")
            String phone, 
            @NotBlank(message = "Country code is required")
            String countryCode
    ) implements Serializable {
    }


    public record PassengerProfileUpdateRequest(
            @NotBlank(message = "Phone is required")
            String phone, 
            @NotBlank(message = "Country code is required")
            String countryCode
    ) implements Serializable {
    }


    public record PassengerProfileResponse(
            Long id,
            String phone,
            String countryCode
    ) implements Serializable {
    }
}
