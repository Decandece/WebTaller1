package com.reservas.Reservaciones.Repository;

import com.reservas.Reservaciones.Entities.BookingItem;
import com.reservas.Reservaciones.Entities.Cabin;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingItemRepository extends JpaRepository<BookingItem, Long> {

    // Lista los segmentos (tramos) de una reserva, ordenados por segmentOrder
    // (1,2,3…)
    List<BookingItem> findByBookingIdOrderBySegmentOrder(Long bookingId);

    // Calcula el total de la reserva sumando los precios de sus ítems
    @Query("SELECT COALESCE(SUM(bi.price), 0) FROM BookingItem bi WHERE bi.booking.id = :bookingId")
    BigDecimal calculateBookingTotal(@Param("bookingId") Long bookingId);

    // Cuenta cuántos asientos han sido vendidos/reservados para un vuelo y cabina
    @Query("SELECT COUNT(bi) FROM BookingItem bi WHERE bi.flight.id = :flightId AND bi.cabin = :cabin")
    long countSoldSeats(@Param("flightId") Long flightId, @Param("cabin") Cabin cabin);
}
