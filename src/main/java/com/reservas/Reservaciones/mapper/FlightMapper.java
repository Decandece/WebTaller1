package com.reservas.Reservaciones.mapper;

import com.reservas.Reservaciones.Dto.FlightDto;
import com.reservas.Reservaciones.Entities.Flight;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;


@Mapper(
    componentModel = "spring",
    uses = {AirlineMapper.class, AirportMapper.class, TagMapper.class},
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface FlightMapper {


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "airline", ignore = true)
    @Mapping(target = "origin", ignore = true)
    @Mapping(target = "destination", ignore = true)
    @Mapping(target = "tags", ignore = true)
    @Mapping(target = "seatInventories", ignore = true)
    Flight toEntity(FlightDto.FlightCreateRequest dto);


    @Mapping(target = "tags", source = "tags", qualifiedByName = "tagsToBasicResponse")
    FlightDto.FlightResponse toResponse(Flight entity);


    @Mapping(target = "airlineCode", source = "airline.code")
    @Mapping(target = "originCode", source = "origin.code")
    @Mapping(target = "destinationCode", source = "destination.code")
    FlightDto.FlightSummaryResponse toSummaryResponse(Flight entity);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "airline", ignore = true)
    @Mapping(target = "origin", ignore = true)
    @Mapping(target = "destination", ignore = true)
    @Mapping(target = "tags", ignore = true)
    @Mapping(target = "seatInventories", ignore = true)
    void updateEntity(@MappingTarget Flight entity, FlightDto.FlightUpdateRequest dto);

    @Named("tagsToBasicResponse")
    default java.util.Set<com.reservas.Reservaciones.Dto.TagDto.TagBasicResponse> tagsToBasicResponse(
            java.util.Set<com.reservas.Reservaciones.Entities.Tag> tags) {
        if (tags == null) {
            return null;
        }
        return tags.stream()
                .map(tag -> new com.reservas.Reservaciones.Dto.TagDto.TagBasicResponse(
                        tag.getId(),
                        tag.getName()))
                .collect(java.util.stream.Collectors.toSet());
    }
}
