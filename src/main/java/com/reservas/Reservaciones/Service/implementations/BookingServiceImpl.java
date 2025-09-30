package com.reservas.Reservaciones.Service.implementations;

import com.reservas.Reservaciones.Dto.BookingDto;
import com.reservas.Reservaciones.Entities.Booking;
import com.reservas.Reservaciones.Entities.BookingItem;
import com.reservas.Reservaciones.Entities.Flight;
import com.reservas.Reservaciones.Entities.Passenger;
import com.reservas.Reservaciones.Repository.BookingRepository;
import com.reservas.Reservaciones.Repository.FlightRepository;
import com.reservas.Reservaciones.Repository.PassengerRepository;
import com.reservas.Reservaciones.Service.interfaces.BookingService;
import com.reservas.Reservaciones.mapper.BookingMapper;
import com.reservas.Reservaciones.mapper.BookingItemMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final PassengerRepository passengerRepository;
    private final FlightRepository flightRepository;
    private final BookingMapper bookingMapper;
    private final BookingItemMapper bookingItemMapper;

    @Override
    public BookingDto.BookingResponse findById(Long id) {
        return bookingRepository.findById(id)
                .map(bookingMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with id: " + id));
    }

    @Override
    public List<BookingDto.BookingResponse> findAll() {
        return bookingRepository.findAll()
                .stream()
                .map(bookingMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public BookingDto.BookingResponse create(BookingDto.BookingCreateRequest req) {
        // 1. Buscar el pasajero por email
        Passenger passenger = passengerRepository.findByEmailIgnoreCase(req.passengerEmail())
                .orElseThrow(
                        () -> new EntityNotFoundException("Passenger not found with email: " + req.passengerEmail()));

        // 2. Crear el booking
        Booking booking = bookingMapper.toEntity(req);
        booking.setPassenger(passenger);

        // 3. Crear los items y asociarlos al booking
        if (req.items() != null) {
            for (var itemDto : req.items()) {
                // Validar que el vuelo existe
                Flight flight = flightRepository.findById(itemDto.flightId())
                        .orElseThrow(
                                () -> new EntityNotFoundException("Flight not found with id: " + itemDto.flightId()));

                // Crear el booking item
                BookingItem item = bookingItemMapper.toEntity(itemDto);
                item.setFlight(flight);
                item.setPrice(calculatePrice(flight, itemDto.cabin())); // Calcular precio

                // Agregar item al booking (método helper)
                booking.addItem(item);
            }
        }

        Booking savedBooking = bookingRepository.save(booking);
        return bookingMapper.toResponse(savedBooking);
    }

    // Método auxiliar para calcular precio (simplificado)
    private BigDecimal calculatePrice(Flight flight, com.reservas.Reservaciones.Entities.Cabin cabin) {
        // Aquí iría la lógica de pricing real
        // Por ahora, precio base según cabina
        return switch (cabin) {
            case ECONOMY -> BigDecimal.valueOf(100);
            case BUSINESS -> BigDecimal.valueOf(300);
            case PREMIUM -> BigDecimal.valueOf(200);
        };
    }

    @Override
    public BookingDto.BookingResponse update(Long id, BookingDto.BookingUpdateRequest req) {
        Booking existingBooking = bookingRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with id: " + id));

        // 1. Limpiar items existentes
        if (existingBooking.getItems() != null) {
            existingBooking.getItems().clear();
        }

        // 2. Agregar nuevos items
        if (req.items() != null) {
            for (var itemDto : req.items()) {
                // Validar que el vuelo existe
                Flight flight = flightRepository.findById(itemDto.flightId())
                        .orElseThrow(
                                () -> new EntityNotFoundException("Flight not found with id: " + itemDto.flightId()));

                // Crear el booking item
                BookingItem item = bookingItemMapper.toEntity(itemDto);
                item.setFlight(flight);
                item.setPrice(calculatePrice(flight, itemDto.cabin()));

                // Agregar item al booking
                existingBooking.addItem(item);
            }
        }

        Booking updatedBooking = bookingRepository.save(existingBooking);
        return bookingMapper.toResponse(updatedBooking);
    }

    @Override
    public void deleteById(Long id) {
        if (!bookingRepository.existsById(id)) {
            throw new EntityNotFoundException("Booking not found with id: " + id);
        }
        bookingRepository.deleteById(id);
    }
}