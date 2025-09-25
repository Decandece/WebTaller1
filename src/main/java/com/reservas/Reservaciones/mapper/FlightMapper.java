package com.reservas.Reservaciones.mapper;

import com.reservas.Reservaciones.Dto.FlightDto;
import com.reservas.Reservaciones.Entities.Flight;
import org.springframework.stereotype.Component;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class FlightMapper {

    private final AirlineMapper airlineMapper;
    private final AirportMapper airportMapper;
    private final TagMapper tagMapper;

    public FlightMapper(AirlineMapper airlineMapper,
            AirportMapper airportMapper,
            TagMapper tagMapper) {
        this.airlineMapper = airlineMapper;
        this.airportMapper = airportMapper;
        this.tagMapper = tagMapper;
    }

    // DTO → Entity (para crear - sin relaciones)
    public Flight toEntity(FlightDto.FlightCreateRequest dto) {
        if (dto == null)
            return null;

        return Flight.builder()
                .number(dto.number())
                .departureTime(dto.departureTime())
                .arrivalTime(dto.arrivalTime())
                .build();
    }

    // Entity → DTO (respuesta completa)
    public FlightDto.FlightResponse toResponse(Flight entity) {
        if (entity == null)
            return null;

        Set<com.reservas.Reservaciones.Dto.TagDto.TagResponse> tagResponses = null;
        if (entity.getTags() != null) {
            tagResponses = entity.getTags().stream()
                    .map(tagMapper::toResponse)
                    .collect(Collectors.toSet());
        }

        return new FlightDto.FlightResponse(
                entity.getId(),
                entity.getNumber(),
                entity.getDepartureTime(),
                entity.getArrivalTime(),
                airlineMapper.toResponse(entity.getAirline()),
                airportMapper.toResponse(entity.getOrigin()),
                airportMapper.toResponse(entity.getDestination()),
                tagResponses);
    }

    // Entity → DTO (respuesta resumida)
    public FlightDto.FlightSummaryResponse toSummaryResponse(Flight entity) {
        if (entity == null)
            return null;

        return new FlightDto.FlightSummaryResponse(
                entity.getId(),
                entity.getNumber(),
                entity.getDepartureTime(),
                entity.getArrivalTime(),
                entity.getAirline() != null ? entity.getAirline().getCode() : null,
                entity.getOrigin() != null ? entity.getOrigin().getCode() : null,
                entity.getDestination() != null ? entity.getDestination().getCode() : null);
    }

    // Para actualizar entidad existente
    public void updateEntity(Flight entity, FlightDto.FlightUpdateRequest dto) {
        if (entity == null || dto == null)
            return;

        entity.setNumber(dto.number());
        entity.setDepartureTime(dto.departureTime());
        entity.setArrivalTime(dto.arrivalTime());
    }
}
