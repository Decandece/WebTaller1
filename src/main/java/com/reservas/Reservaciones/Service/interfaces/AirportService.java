package com.reservas.Reservaciones.Service.interfaces;

import com.reservas.Reservaciones.Dto.AirportDto;
import java.util.List;

public interface AirportService {
    List<AirportDto.AirportResponse> findAll();
    AirportDto.AirportResponse findById(Long id);
    AirportDto.AirportResponse create(AirportDto.AirportCreateRequest req);
    AirportDto.AirportResponse update(Long id, AirportDto.AirportUpdateRequest req);
    void deleteById(Long id);
}
