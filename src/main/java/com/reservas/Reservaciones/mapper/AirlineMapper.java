package com.reservas.Reservaciones.mapper;

import com.reservas.Reservaciones.Dto.AirlineDto;
import com.reservas.Reservaciones.Entities.Airline;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface AirlineMapper {


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "flights", ignore = true)
    Airline toEntity(AirlineDto.AirlineCreateRequest dto);


    AirlineDto.AirlineResponse toResponse(Airline entity);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "flights", ignore = true)
    void updateEntity(@MappingTarget Airline entity, AirlineDto.AirlineUpdateRequest dto);
}
