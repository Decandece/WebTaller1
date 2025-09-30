package com.reservas.Reservaciones.Repository;

import com.reservas.Reservaciones.Entities.Booking;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // pagina las reservas de un pasajero (match por email, ignorando caso)
    // ordenadas por fecha de creación descendente.
    Page<Booking> findByPassengerEmailIgnoreCaseOrderByCreatedAtDesc(String email, Pageable pageable);

    // Trae una reserva por id precargando items, items.flight y passenger
    @Query("""
            SELECT DISTINCT b FROM Booking b
            LEFT JOIN FETCH b.passenger
            LEFT JOIN FETCH b.items i
            LEFT JOIN FETCH i.flight
            WHERE b.id = :id
            """)
    Optional<Booking> findByIdWithAllAssociations(@Param("id") Long id);

}
