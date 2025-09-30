package com.reservas.Reservaciones.Service.interfaces;

import com.reservas.Reservaciones.Dto.BookingItemDto;
import java.util.List;

public interface BookingItemService {
    List<BookingItemDto.BookingItemResponse> findAll();
    BookingItemDto.BookingItemResponse findById(Long id);
    BookingItemDto.BookingItemResponse create(BookingItemDto.BookingItemCreateRequest req);
    BookingItemDto.BookingItemResponse update(Long id, BookingItemDto.BookingItemUpdateRequest req);
    void deleteById(Long id);
}
