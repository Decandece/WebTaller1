package com.reservas.Reservaciones.Service.implementations;

import com.reservas.Reservaciones.Dto.BookingItemDto;
import com.reservas.Reservaciones.Entities.BookingItem;
import com.reservas.Reservaciones.Repository.BookingItemRepository;
import com.reservas.Reservaciones.Service.interfaces.BookingItemService;
import com.reservas.Reservaciones.mapper.BookingItemMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingItemServiceImpl implements BookingItemService {

    private final BookingItemRepository bookingItemRepository;
    private final BookingItemMapper bookingItemMapper;

    @Override
    public BookingItemDto.BookingItemResponse findById(Long id) {
        return bookingItemRepository.findById(id)
                .map(bookingItemMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("BookingItem not found with id: " + id));
    }

    @Override
    public List<BookingItemDto.BookingItemResponse> findAll() {
        return bookingItemRepository.findAll()
                .stream()
                .map(bookingItemMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public BookingItemDto.BookingItemResponse create(BookingItemDto.BookingItemCreateRequest req) {
        BookingItem bookingItem = bookingItemMapper.toEntity(req);
        BookingItem savedBookingItem = bookingItemRepository.save(bookingItem);
        return bookingItemMapper.toResponse(savedBookingItem);
    }

    @Override
    public BookingItemDto.BookingItemResponse update(Long id, BookingItemDto.BookingItemUpdateRequest req) {
        BookingItem existingBookingItem = bookingItemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("BookingItem not found with id: " + id));

        bookingItemMapper.updateEntity(existingBookingItem, req);
        BookingItem updatedBookingItem = bookingItemRepository.save(existingBookingItem);
        return bookingItemMapper.toResponse(updatedBookingItem);
    }

    @Override
    public void deleteById(Long id) {
        if (!bookingItemRepository.existsById(id)) {
            throw new EntityNotFoundException("BookingItem not found with id: " + id);
        }
        bookingItemRepository.deleteById(id);
    }
}