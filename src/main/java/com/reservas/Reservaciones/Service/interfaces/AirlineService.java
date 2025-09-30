package com.reservas.Reservaciones.Service.interfaces;

import com.reservas.Reservaciones.Dto.AirlineDto;

import java.util.List;

public interface AirlineService {

    AirlineDto.AirlineResponse findById(Long id);
    List<AirlineDto.AirlineResponse> findAll();
    AirlineDto.AirlineResponse create (AirlineDto.AirlineCreateRequest req);
    AirlineDto.AirlineResponse update (Long id, AirlineDto.AirlineUpdateRequest req);
    void deleteById(Long id);

}
