package com.reservas.Reservaciones.Service.implementations;

import com.reservas.Reservaciones.Dto.PassengerProfileDto;
import com.reservas.Reservaciones.Entities.PassengerProfile;
import com.reservas.Reservaciones.Repository.PassengerProfileRepository;
import com.reservas.Reservaciones.Repository.PassengerRepository;
import com.reservas.Reservaciones.Service.interfaces.PassengerProfileService;
import com.reservas.Reservaciones.mapper.PassengerProfileMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PassengerProfileServiceImpl implements PassengerProfileService {

    private final PassengerProfileRepository passengerProfileRepository;
    private final PassengerRepository passengerRepository;
    private final PassengerProfileMapper passengerProfileMapper;

    @Override
    public PassengerProfileDto.PassengerProfileResponse findById(Long id) {
        return passengerProfileRepository.findById(id)
                .map(passengerProfileMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("PassengerProfile not found with id: " + id));
    }

    @Override
    public List<PassengerProfileDto.PassengerProfileResponse> findAll() {
        return passengerProfileRepository.findAll()
                .stream()
                .map(passengerProfileMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PassengerProfileDto.PassengerProfileResponse create(PassengerProfileDto.PassengerProfileCreateRequest req) {
        PassengerProfile passengerProfile = passengerProfileMapper.toEntity(req);
        PassengerProfile savedPassengerProfile = passengerProfileRepository.save(passengerProfile);
        return passengerProfileMapper.toResponse(savedPassengerProfile);
    }

    @Override
    public PassengerProfileDto.PassengerProfileResponse update(Long id,
            PassengerProfileDto.PassengerProfileUpdateRequest req) {
        PassengerProfile existingPassengerProfile = passengerProfileRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("PassengerProfile not found with id: " + id));

        passengerProfileMapper.updateEntity(existingPassengerProfile, req);
        PassengerProfile updatedPassengerProfile = passengerProfileRepository.save(existingPassengerProfile);
        return passengerProfileMapper.toResponse(updatedPassengerProfile);
    }

    @Override
    public void deleteById(Long id) {
        if (!passengerProfileRepository.existsById(id)) {
            throw new EntityNotFoundException("PassengerProfile not found with id: " + id);
        }

        PassengerProfile profile = passengerProfileRepository.findById(id).orElse(null);
        if (profile != null && profile.getPassenger() != null) {
            profile.getPassenger().setProfile(null);
            passengerRepository.save(profile.getPassenger());
        }

        passengerProfileRepository.deleteById(id);
    }
}