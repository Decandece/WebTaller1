package com.reservas.Reservaciones.Service.implementations;

import com.reservas.Reservaciones.Dto.AirlineDto;
import com.reservas.Reservaciones.Entities.Airline;
import com.reservas.Reservaciones.Repository.AirlineRepository;
import com.reservas.Reservaciones.Service.interfaces.AirlineService;
import com.reservas.Reservaciones.mapper.AirlineMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AirlineServiceImpl implements AirlineService {

    private final AirlineRepository airlineRepository;
    private final AirlineMapper airlineMapper;

    @Override
    public AirlineDto.AirlineResponse findById(Long id) {
        return airlineRepository.findById(id)
                .map(airlineMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Airline not found with id: " + id));
    }

    @Override
    public List<AirlineDto.AirlineResponse> findAll() {
        return airlineRepository.findAll()
                .stream()
                .map(airlineMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AirlineDto.AirlineResponse create(AirlineDto.AirlineCreateRequest req) {
        if (airlineRepository.findByCode(req.code()).isPresent()) {
            throw new IllegalArgumentException("Airline with code " + req.code() + " already exists");
        }

        Airline airline = airlineMapper.toEntity(req);

        Airline savedAirline = airlineRepository.save(airline);

        return airlineMapper.toResponse(savedAirline);
    }

    @Override
    public AirlineDto.AirlineResponse update(Long id, AirlineDto.AirlineUpdateRequest req) {

        //Verificamos si el codigo existe
        Airline existingAirline = airlineRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Airline not found with id: " + id));

        // Verificar si el nuevo código ya está en uso por otra aerolínea
        airlineRepository.findByCode(req.code())
                .filter(airline -> !airline.getId().equals(id))
                .ifPresent(airline -> {
                    throw new IllegalArgumentException("Airline code " + req.code() + " is already in use");
                });

        airlineMapper.updateEntity(existingAirline, req);
        Airline updatedAirline = airlineRepository.save(existingAirline);
        return airlineMapper.toResponse(updatedAirline);
    }

    @Override
    public void deleteById(Long id) {
        if (!airlineRepository.existsById(id)) {
            throw new EntityNotFoundException("Airline not found with id: " + id);
        }
        airlineRepository.deleteById(id);
    }
}
