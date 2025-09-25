package com.reservas.Reservaciones.Dto;

import java.io.Serializable;

public class PassengerDto {

        public record PassengerCreateRequest(
                        String fullName,
                        String email,
                        String phone,
                        String countryCode) implements Serializable {
        }

        public record PassengerUpdateRequest(
                        String fullName,
                        String email,
                        String phone,
                        String countryCode) implements Serializable {
        }

        public record PassengerResponse(
                        Long id,
                        String fullName,
                        String email,
                        PassengerProfileDto.PassengerProfileResponse profile) implements Serializable {
        }

        // DTO básico para uso en otros contextos (sin perfil)
        public record PassengerBasicResponse(
                        Long id,
                        String fullName,
                        String email) implements Serializable {
        }
}