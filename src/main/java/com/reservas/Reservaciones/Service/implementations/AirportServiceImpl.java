package com.reservas.Reservaciones.Service.implementations;

import com.reservas.Reservaciones.Dto.AirportDto;
import com.reservas.Reservaciones.Entities.Airport;
import com.reservas.Reservaciones.Repository.AirportRepository;
import com.reservas.Reservaciones.Service.interfaces.AirportService;
import com.reservas.Reservaciones.mapper.AirportMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AirportServiceImpl implements AirportService {

    private final AirportRepository airportRepository;
    private final AirportMapper airportMapper;

    @Override
    public AirportDto.AirportResponse findById(Long id) {
        return airportRepository.findById(id)
                .map(airportMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Airport not found with id: " + id));
    }

    @Override
    public List<AirportDto.AirportResponse> findAll() {
        return airportRepository.findAll()
                .stream()
                .map(airportMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AirportDto.AirportResponse create(AirportDto.AirportCreateRequest req) {
        if (airportRepository.findByCode(req.code()).isPresent()) {
            throw new IllegalArgumentException("Airport with code " + req.code() + " already exists");
        }

        Airport airport = airportMapper.toEntity(req);
        Airport savedAirport = airportRepository.save(airport);
        return airportMapper.toResponse(savedAirport);
    }

    @Override
    public AirportDto.AirportResponse update(Long id, AirportDto.AirportUpdateRequest req) {

        //Verificamos si el aeropuerto existe
        Airport existingAirport = airportRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Airport not found with id: " + id));

        // Verificar si el nuevo código ya está en uso por otro aeropuerto
        airportRepository.findByCode(req.code())
                .filter(airport -> !airport.getId().equals(id))
                .ifPresent(airport -> {
                    throw new IllegalArgumentException("Airport code " + req.code() + " is already in use");
                });

        airportMapper.updateEntity(existingAirport, req);
        Airport updatedAirport = airportRepository.save(existingAirport);
        return airportMapper.toResponse(updatedAirport);
    }

    @Override
    public void deleteById(Long id) {
        if (!airportRepository.existsById(id)) {
            throw new EntityNotFoundException("Airport not found with id: " + id);
        }
        airportRepository.deleteById(id);
    }
}