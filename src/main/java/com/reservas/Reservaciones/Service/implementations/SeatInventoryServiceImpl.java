package com.reservas.Reservaciones.Service.implementations;

import com.reservas.Reservaciones.Dto.SeatInventoryDto;
import com.reservas.Reservaciones.Entities.Flight;
import com.reservas.Reservaciones.Entities.SeatInventory;
import com.reservas.Reservaciones.Repository.FlightRepository;
import com.reservas.Reservaciones.Repository.SeatInventoryRepository;
import com.reservas.Reservaciones.Service.interfaces.SeatInventoryService;
import com.reservas.Reservaciones.mapper.SeatInventoryMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SeatInventoryServiceImpl implements SeatInventoryService {

    private final SeatInventoryRepository seatInventoryRepository;
    private final FlightRepository flightRepository;
    private final SeatInventoryMapper seatInventoryMapper;

    @Override
    public SeatInventoryDto.SeatInventoryResponse findById(Long id) {
        return seatInventoryRepository.findById(id)
                .map(seatInventoryMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("SeatInventory not found with id: " + id));
    }

    @Override
    public List<SeatInventoryDto.SeatInventoryResponse> findAll() {
        return seatInventoryRepository.findAll()
                .stream()
                .map(seatInventoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public SeatInventoryDto.SeatInventoryResponse create(SeatInventoryDto.SeatInventoryCreateRequest req) {
        // 1. Crear la entidad base
        SeatInventory seatInventory = seatInventoryMapper.toEntity(req);

        // 2. Resolver la relación con Flight
        Flight flight = flightRepository.findById(req.flightId())
                .orElseThrow(() -> new EntityNotFoundException("Flight not found with id: " + req.flightId()));
        seatInventory.setFlight(flight);

        SeatInventory savedSeatInventory = seatInventoryRepository.save(seatInventory);
        return seatInventoryMapper.toResponse(savedSeatInventory);
    }

    @Override
    public SeatInventoryDto.SeatInventoryResponse update(Long id, SeatInventoryDto.SeatInventoryUpdateRequest req) {
        SeatInventory existingSeatInventory = seatInventoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("SeatInventory not found with id: " + id));

        seatInventoryMapper.updateEntity(existingSeatInventory, req);
        SeatInventory updatedSeatInventory = seatInventoryRepository.save(existingSeatInventory);
        return seatInventoryMapper.toResponse(updatedSeatInventory);
    }

    @Override
    public void deleteById(Long id) {
        if (!seatInventoryRepository.existsById(id)) {
            throw new EntityNotFoundException("SeatInventory not found with id: " + id);
        }
        seatInventoryRepository.deleteById(id);
    }
}