package com.reservas.Reservaciones.Service.implementations;

import com.reservas.Reservaciones.Dto.FlightDto;
import com.reservas.Reservaciones.Entities.Airline;
import com.reservas.Reservaciones.Entities.Airport;
import com.reservas.Reservaciones.Entities.Flight;
import com.reservas.Reservaciones.Entities.Tag;
import com.reservas.Reservaciones.Repository.AirlineRepository;
import com.reservas.Reservaciones.Repository.AirportRepository;
import com.reservas.Reservaciones.Repository.FlightRepository;
import com.reservas.Reservaciones.Repository.TagRepository;
import com.reservas.Reservaciones.Service.interfaces.FlightService;
import com.reservas.Reservaciones.mapper.FlightMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class FlightServiceImpl implements FlightService {

    private final FlightRepository flightRepository;
    private final AirlineRepository airlineRepository;
    private final AirportRepository airportRepository;
    private final TagRepository tagRepository;
    private final FlightMapper flightMapper;

    @Override
    public FlightDto.FlightResponse findById(Long id) {
        return flightRepository.findById(id)
                .map(flightMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Flight not found with id: " + id));
    }

    @Override
    public List<FlightDto.FlightResponse> findAll() {
        return flightRepository.findAll()
                .stream()
                .map(flightMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public FlightDto.FlightResponse create(FlightDto.FlightCreateRequest req) {
        // 1. Crear la entidad base
        Flight flight = flightMapper.toEntity(req);

        // 2. Resolver relaciones
        setFlightRelations(flight, req.airlineId(), req.originAirportId(), req.destinationAirportId(), req.tagIds());

        Flight savedFlight = flightRepository.save(flight);
        return flightMapper.toResponse(savedFlight);
    }

    @Override
    public FlightDto.FlightResponse update(Long id, FlightDto.FlightUpdateRequest req) {
        Flight existingFlight = flightRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Flight not found with id: " + id));

        // 1. Actualizar campos básicos
        flightMapper.updateEntity(existingFlight, req);

        // 2. Actualizar relaciones
        setFlightRelations(existingFlight, req.airlineId(), req.originAirportId(), req.destinationAirportId(),
                req.tagIds());

        Flight updatedFlight = flightRepository.save(existingFlight);
        return flightMapper.toResponse(updatedFlight);
    }

    // Método auxiliar para resolver relaciones
    private void setFlightRelations(Flight flight, Long airlineId, Long originId, Long destinationId,
            Set<Long> tagIds) {
        // Resolver airline
        if (airlineId != null) {
            Airline airline = airlineRepository.findById(airlineId)
                    .orElseThrow(() -> new EntityNotFoundException("Airline not found with id: " + airlineId));
            flight.setAirline(airline);
        }

        // Resolver origin airport
        if (originId != null) {
            Airport origin = airportRepository.findById(originId)
                    .orElseThrow(() -> new EntityNotFoundException("Origin airport not found with id: " + originId));
            flight.setOrigin(origin);
        }

        // Resolver destination airport
        if (destinationId != null) {
            Airport destination = airportRepository.findById(destinationId)
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Destination airport not found with id: " + destinationId));
            flight.setDestination(destination);
        }

        // Resolver tags
        if (tagIds != null && !tagIds.isEmpty()) {
            Set<Tag> tags = new HashSet<>();
            for (Long tagId : tagIds) {
                Tag tag = tagRepository.findById(tagId)
                        .orElseThrow(() -> new EntityNotFoundException("Tag not found with id: " + tagId));
                tags.add(tag);
            }
            flight.setTags(tags);
        }
    }

    @Override
    public void deleteById(Long id) {
        if (!flightRepository.existsById(id)) {
            throw new EntityNotFoundException("Flight not found with id: " + id);
        }
        flightRepository.deleteById(id);
    }
}