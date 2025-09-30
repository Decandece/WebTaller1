package com.reservas.Reservaciones.Service.implementations;

import com.reservas.Reservaciones.Dto.PassengerDto;
import com.reservas.Reservaciones.Entities.Passenger;
import com.reservas.Reservaciones.Repository.PassengerRepository;
import com.reservas.Reservaciones.Service.interfaces.PassengerService;
import com.reservas.Reservaciones.mapper.PassengerMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PassengerServiceImpl implements PassengerService {

    private final PassengerRepository passengerRepository;
    private final PassengerMapper passengerMapper;

    @Override
    public PassengerDto.PassengerResponse findById(Long id) {
        return passengerRepository.findById(id)
                .map(passengerMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Passenger not found with id: " + id));
    }

    @Override
    public List<PassengerDto.PassengerResponse> findAll() {
        return passengerRepository.findAll()
                .stream()
                .map(passengerMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PassengerDto.PassengerResponse create(PassengerDto.PassengerCreateRequest req) {
        Passenger passenger = passengerMapper.toEntity(req);
        Passenger savedPassenger = passengerRepository.save(passenger);
        return passengerMapper.toResponse(savedPassenger);
    }

    @Override
    public PassengerDto.PassengerResponse update(Long id, PassengerDto.PassengerUpdateRequest req) {
        Passenger existingPassenger = passengerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Passenger not found with id: " + id));

        passengerMapper.updateEntity(existingPassenger, req);
        Passenger updatedPassenger = passengerRepository.save(existingPassenger);
        return passengerMapper.toResponse(updatedPassenger);
    }

    @Override
    public void deleteById(Long id) {
        if (!passengerRepository.existsById(id)) {
            throw new EntityNotFoundException("Passenger not found with id: " + id);
        }
        passengerRepository.deleteById(id);
    }
}