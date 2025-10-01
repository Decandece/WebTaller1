package com.reservas.Reservaciones.mapper;

import com.reservas.Reservaciones.Dto.PassengerDto;
import com.reservas.Reservaciones.Dto.PassengerProfileDto;
import com.reservas.Reservaciones.Entities.Passenger;
import com.reservas.Reservaciones.Entities.PassengerProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;


@Mapper(
    componentModel = "spring",
    uses = {PassengerProfileMapper.class},
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface PassengerMapper {


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "profile", source = "dto", qualifiedByName = "createProfile")
    @Mapping(target = "bookings", ignore = true)
    Passenger toEntity(PassengerDto.PassengerCreateRequest dto);


    PassengerDto.PassengerBasicResponse toBasicResponse(Passenger entity);


    PassengerDto.PassengerResponse toResponse(Passenger entity);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "profile.phone", source = "phone")
    @Mapping(target = "profile.countryCode", source = "countryCode")
    @Mapping(target = "bookings", ignore = true)
    void updateEntity(@MappingTarget Passenger entity, PassengerDto.PassengerUpdateRequest dto);


    @Named("createProfile")
    default PassengerProfile createProfile(PassengerDto.PassengerCreateRequest dto) {
        if (dto == null) {
            return null;
        }
        return PassengerProfile.builder()
                .phone(dto.phone())
                .countryCode(dto.countryCode())
                .build();
    }
}
