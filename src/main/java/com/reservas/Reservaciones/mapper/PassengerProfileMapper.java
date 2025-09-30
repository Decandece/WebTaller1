package com.reservas.Reservaciones.mapper;

import com.reservas.Reservaciones.Dto.PassengerProfileDto;
import com.reservas.Reservaciones.Entities.PassengerProfile;
import org.springframework.stereotype.Component;

@Component
public class PassengerProfileMapper {

    // DTO → Entity (para crear)
    public PassengerProfile toEntity(PassengerProfileDto.PassengerProfileCreateRequest dto) {
        if (dto == null)
            return null;

        return PassengerProfile.builder()
                .phone(dto.phone())
                .countryCode(dto.countryCode())
                .build();
    }

    // Entity → DTO (respuesta)
    public PassengerProfileDto.PassengerProfileResponse toResponse(PassengerProfile entity) {
        if (entity == null)
            return null;

        return new PassengerProfileDto.PassengerProfileResponse(
                entity.getId(),
                entity.getPhone(),
                entity.getCountryCode());
    }

    // Para actualizar entidad existente
    public void updateEntity(PassengerProfile entity, PassengerProfileDto.PassengerProfileUpdateRequest dto) {
        if (entity == null || dto == null)
            return;

        entity.setPhone(dto.phone());
        entity.setCountryCode(dto.countryCode());
    }
}
