package com.reservas.Reservaciones.mapper;

import com.reservas.Reservaciones.Dto.PassengerProfileDto;
import com.reservas.Reservaciones.Entities.PassengerProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;


@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface PassengerProfileMapper {


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passenger", ignore = true)
    PassengerProfile toEntity(PassengerProfileDto.PassengerProfileCreateRequest dto);


    PassengerProfileDto.PassengerProfileResponse toResponse(PassengerProfile entity);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passenger", ignore = true)
    void updateEntity(@MappingTarget PassengerProfile entity, PassengerProfileDto.PassengerProfileUpdateRequest dto);
}
