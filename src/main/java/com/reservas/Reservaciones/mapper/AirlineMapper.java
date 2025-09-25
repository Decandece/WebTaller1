package com.reservas.Reservaciones.mapper;

import com.reservas.Reservaciones.Dto.AirlineDto;
import com.reservas.Reservaciones.Entities.Airline;
import org.springframework.stereotype.Component;

@Component
public class AirlineMapper {

    // DTO → Entity (para crear)
    public Airline toEntity(AirlineDto.AirlineCreateRequest dto) {
        if (dto == null)
            return null;

        return Airline.builder()
                .code(dto.code())
                .name(dto.name())
                .build();
    }

    // Entity → DTO (respuesta)
    public AirlineDto.AirlineResponse toResponse(Airline entity) {
        if (entity == null)
            return null;

        return new AirlineDto.AirlineResponse(
                entity.getId(),
                entity.getCode(),
                entity.getName());
    }

    // Para actualizar entidad existente
    public void updateEntity(Airline entity, AirlineDto.AirlineUpdateRequest dto) {
        if (entity == null || dto == null)
            return;

        entity.setCode(dto.code());
        entity.setName(dto.name());
    }
}
