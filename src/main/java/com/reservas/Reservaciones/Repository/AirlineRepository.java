package com.reservas.Reservaciones.Repository;

import com.reservas.Reservaciones.Entities.Airline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AirlineRepository extends JpaRepository<Airline, Long> {

    // Recupera una aerolínea por su código IATA (p. ej., "AV")
    Optional<Airline> findByCode(String code);



}
