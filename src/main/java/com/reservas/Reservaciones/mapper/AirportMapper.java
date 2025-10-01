package com.reservas.Reservaciones.mapper;

import com.reservas.Reservaciones.Dto.AirportDto;
import com.reservas.Reservaciones.Entities.Airport;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;


@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface AirportMapper {


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "departingFlights", ignore = true)
    @Mapping(target = "arrivingFlights", ignore = true)
    Airport toEntity(AirportDto.AirportCreateRequest dto);


    AirportDto.AirportResponse toResponse(Airport entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "departingFlights", ignore = true)
    @Mapping(target = "arrivingFlights", ignore = true)
    void updateEntity(@MappingTarget Airport entity, AirportDto.AirportUpdateRequest dto);
}
