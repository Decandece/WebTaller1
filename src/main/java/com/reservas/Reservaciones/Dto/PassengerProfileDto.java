package com.reservas.Reservaciones.Dto;

import java.io.Serializable;


public class PassengerProfileDto {


    public record PassengerProfileCreateRequest(
            String phone, 
            String countryCode
    ) implements Serializable {
    }


    public record PassengerProfileUpdateRequest(
            String phone, 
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
