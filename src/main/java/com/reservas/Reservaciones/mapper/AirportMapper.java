package com.reservas.Reservaciones.mapper;

import com.reservas.Reservaciones.Dto.AirportDto;
import com.reservas.Reservaciones.Entities.Airport;
import org.springframework.stereotype.Component;

@Component
public class AirportMapper {

    // DTO → Entity (para crear)
    public Airport toEntity(AirportDto.AirportCreateRequest dto) {
        if (dto == null)
            return null;

        return Airport.builder()
                .code(dto.code())
                .name(dto.name())
                .city(dto.city())
                .build();
    }

    // Entity → DTO (respuesta)
    public AirportDto.AirportResponse toResponse(Airport entity) {
        if (entity == null)
            return null;

        return new AirportDto.AirportResponse(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getCity());
    }

    // Para actualizar entidad existente
    public void updateEntity(Airport entity, AirportDto.AirportUpdateRequest dto) {
        if (entity == null || dto == null)
            return;

        entity.setCode(dto.code());
        entity.setName(dto.name());
        entity.setCity(dto.city());
    }
}
