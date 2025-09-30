package com.reservas.Reservaciones.Service.interfaces;

import com.reservas.Reservaciones.Dto.BookingDto;
import java.util.List;

public interface BookingService {
    List<BookingDto.BookingResponse> findAll();
    BookingDto.BookingResponse findById(Long id);
    BookingDto.BookingResponse create(BookingDto.BookingCreateRequest req);
    BookingDto.BookingResponse update(Long id, BookingDto.BookingUpdateRequest req);
    void deleteById(Long id);
}
