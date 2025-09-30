package com.reservas.Reservaciones.Service.interfaces;

import com.reservas.Reservaciones.Dto.FlightDto;
import java.util.List;

public interface FlightService {
    List<FlightDto.FlightResponse> findAll();
    FlightDto.FlightResponse findById(Long id);
    FlightDto.FlightResponse create(FlightDto.FlightCreateRequest req);
    FlightDto.FlightResponse update(Long id, FlightDto.FlightUpdateRequest req);
    void deleteById(Long id);
}
