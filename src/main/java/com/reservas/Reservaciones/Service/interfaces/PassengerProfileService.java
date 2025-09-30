package com.reservas.Reservaciones.Service.interfaces;

import com.reservas.Reservaciones.Dto.PassengerProfileDto;
import java.util.List;

public interface PassengerProfileService {
    List<PassengerProfileDto.PassengerProfileResponse> findAll();
    PassengerProfileDto.PassengerProfileResponse findById(Long id);
    PassengerProfileDto.PassengerProfileResponse create(PassengerProfileDto.PassengerProfileCreateRequest req);
    PassengerProfileDto.PassengerProfileResponse update(Long id, PassengerProfileDto.PassengerProfileUpdateRequest req);
    void deleteById(Long id);
}
