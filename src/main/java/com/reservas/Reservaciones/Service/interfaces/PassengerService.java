package com.reservas.Reservaciones.Service.interfaces;

import com.reservas.Reservaciones.Dto.PassengerDto;
import java.util.List;

public interface PassengerService {
    List<PassengerDto.PassengerResponse> findAll();
    PassengerDto.PassengerResponse findById(Long id);
    PassengerDto.PassengerResponse create(PassengerDto.PassengerCreateRequest req);
    PassengerDto.PassengerResponse update(Long id, PassengerDto.PassengerUpdateRequest req);
    void deleteById(Long id);
}
