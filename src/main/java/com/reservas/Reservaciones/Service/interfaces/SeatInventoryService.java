package com.reservas.Reservaciones.Service.interfaces;

import com.reservas.Reservaciones.Dto.SeatInventoryDto;
import java.util.List;

public interface SeatInventoryService {
    List<SeatInventoryDto.SeatInventoryResponse> findAll();
    SeatInventoryDto.SeatInventoryResponse findById(Long id);
    SeatInventoryDto.SeatInventoryResponse create(SeatInventoryDto.SeatInventoryCreateRequest req);
    SeatInventoryDto.SeatInventoryResponse update(Long id, SeatInventoryDto.SeatInventoryUpdateRequest req);
    void deleteById(Long id);
}
