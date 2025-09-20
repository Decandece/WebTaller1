package com.reservas.Reservaciones.Repository;

import com.reservas.Reservaciones.Entities.SeatInventory;
import com.reservas.Reservaciones.Entities.Cabin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SeatInventoryRepository extends JpaRepository<SeatInventory, Long> {

        // Obtiene el registro de inventario de asientos para una cabina específica de
        // un vuelo
        Optional<SeatInventory> findByFlightIdAndCabin(Long flightId, Cabin cabin);

        // Verifica si availableSeats >= min para ese vuelo y cabina
        @Query("SELECT COALESCE(" +
                        "(SELECT CASE WHEN s.availableSeats >= :min THEN true ELSE false END " +
                        "FROM SeatInventory s WHERE s.flight.id = :flightId AND s.cabin = :cabin), " +
                        "false)")
        boolean hasMinimumAvailableSeats(
                        @Param("flightId") Long flightId,
                        @Param("cabin") Cabin cabin,
                        @Param("min") Integer min);

}
