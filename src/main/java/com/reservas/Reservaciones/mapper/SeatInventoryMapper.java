package com.reservas.Reservaciones.mapper;

import com.reservas.Reservaciones.Dto.SeatInventoryDto;
import com.reservas.Reservaciones.Entities.SeatInventory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;


@Mapper(
    componentModel = "spring",
    uses = {FlightMapper.class},
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface SeatInventoryMapper {


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "flight", ignore = true)
    SeatInventory toEntity(SeatInventoryDto.SeatInventoryCreateRequest dto);


    @Mapping(target = "flight", source = "flight")
    SeatInventoryDto.SeatInventoryResponse toResponse(SeatInventory entity);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "flight", ignore = true)
    void updateEntity(@MappingTarget SeatInventory entity, SeatInventoryDto.SeatInventoryUpdateRequest dto);
}
