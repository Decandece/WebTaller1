package com.reservas.Reservaciones.Dto;

import java.io.Serializable;
import java.util.Set;

public class TagDto {

        public record TagCreateRequest(
                        String name) implements Serializable {
        }

        public record TagUpdateRequest(
                        String name) implements Serializable {
        }

        public record TagResponse(
                        Long id,
                        String name,
                        Set<FlightDto.FlightSummaryResponse> flights) implements Serializable {
        }

        // DTO básico para uso en otros contextos
        public record TagBasicResponse(
                        Long id,
                        String name) implements Serializable {
        }
}
