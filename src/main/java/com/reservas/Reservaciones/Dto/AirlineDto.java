package com.reservas.Reservaciones.Dto;

import java.io.Serializable;


public class AirlineDto {
    

    public record AirlineCreateRequest(
            String code, 
            String name
    ) implements Serializable {
    }


    public record AirlineUpdateRequest(
            String code, 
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