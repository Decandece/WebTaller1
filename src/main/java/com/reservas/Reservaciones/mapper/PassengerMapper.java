package com.reservas.Reservaciones.mapper;

import com.reservas.Reservaciones.Dto.PassengerDto;
import com.reservas.Reservaciones.Dto.PassengerProfileDto;
import com.reservas.Reservaciones.Entities.Passenger;
import org.springframework.stereotype.Component;

@Component
public class PassengerMapper {

    // DTO → Entity (para crear)
    public Passenger toEntity(PassengerDto.PassengerCreateRequest dto) {
        if (dto == null)
            return null;

        // Crear el perfil
        com.reservas.Reservaciones.Entities.PassengerProfile profile = com.reservas.Reservaciones.Entities.PassengerProfile
                .builder()
                .phone(dto.phone())
                .countryCode(dto.countryCode())
                .build();

        // Crear el pasajero con el perfil
        return Passenger.builder()
                .fullName(dto.fullName())
                .email(dto.email())
                .profile(profile)
                .build();
    }

    // Entity → DTO (respuesta básica)
    public PassengerDto.PassengerBasicResponse toBasicResponse(Passenger entity) {
        if (entity == null)
            return null;

        return new PassengerDto.PassengerBasicResponse(
                entity.getId(),
                entity.getFullName(),
                entity.getEmail());
    }

    // Entity → DTO (respuesta completa con perfil)
    public PassengerDto.PassengerResponse toResponse(Passenger entity) {
        if (entity == null)
            return null;

        PassengerProfileDto.PassengerProfileResponse profileResponse = null;
        if (entity.getProfile() != null) {
            profileResponse = new PassengerProfileDto.PassengerProfileResponse(
                    entity.getProfile().getId(),
                    entity.getProfile().getPhone(),
                    entity.getProfile().getCountryCode());
        }

        return new PassengerDto.PassengerResponse(
                entity.getId(),
                entity.getFullName(),
                entity.getEmail(),
                profileResponse);
    }

    // Para actualizar entidad existente
    public void updateEntity(Passenger entity, PassengerDto.PassengerUpdateRequest dto) {
        if (entity == null || dto == null)
            return;

        entity.setFullName(dto.fullName());
        entity.setEmail(dto.email());

        // Actualizar perfil si existe
        if (entity.getProfile() != null) {
            entity.getProfile().setPhone(dto.phone());
            entity.getProfile().setCountryCode(dto.countryCode());
        }
    }
}
