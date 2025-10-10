package com.reservas.Reservaciones.Dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;


public class PassengerDto {


    public record PassengerCreateRequest(
            @NotBlank(message = "Full name is required")
            String fullName,
            @NotBlank(message = "Email is required")
            @Email(message = "Email should be valid")
            String email,
            @NotBlank(message = "Phone is required")
            String phone,
            @NotBlank(message = "Country code is required")
            String countryCode
    ) implements Serializable {
    }

    public record PassengerUpdateRequest(
            @NotBlank(message = "Full name is required")
            String fullName,
            @NotBlank(message = "Email is required")
            @Email(message = "Email should be valid")
            String email,
            @NotBlank(message = "Phone is required")
            String phone,
            @NotBlank(message = "Country code is required")
            String countryCode
    ) implements Serializable {
    }


    public record PassengerResponse(
            Long id,
            String fullName,
            String email,
            PassengerProfileDto.PassengerProfileResponse profile
    ) implements Serializable {
    }


    public record PassengerBasicResponse(
            Long id,
            String fullName,
            String email
    ) implements Serializable {
    }
}