package com.reservas.Reservaciones.Repository;

import com.reservas.Reservaciones.Entities.Airport;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AirportRepository extends JpaRepository<Airport, Long> {

    // Recupera una aerolínea por su código
    Optional<Airport> findByCode(String code);
}
