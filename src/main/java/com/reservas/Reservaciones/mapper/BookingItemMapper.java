package com.reservas.Reservaciones.mapper;

import com.reservas.Reservaciones.Dto.BookingItemDto;
import com.reservas.Reservaciones.Entities.BookingItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;


@Mapper(
    componentModel = "spring",
    uses = {FlightMapper.class},
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface BookingItemMapper {


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "booking", ignore = true)
    @Mapping(target = "flight", ignore = true)
    @Mapping(target = "price", ignore = true)
    BookingItem toEntity(BookingItemDto.BookingItemCreateRequest dto);


    @Mapping(target = "flight", source = "flight")
    BookingItemDto.BookingItemResponse toResponse(BookingItem entity);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "booking", ignore = true)
    @Mapping(target = "flight", ignore = true)
    void updateEntity(@MappingTarget BookingItem entity, BookingItemDto.BookingItemUpdateRequest dto);
}
