package com.reservas.Reservaciones.Repository;

import com.reservas.Reservaciones.Entities.Flight;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {

        // Lista vuelos operados por una aerolínea (match por nombre)
        Page<Flight> findByAirlineName(String airlineName, Pageable pageable);

        // Busca vuelos por origen, destino y ventana de salida; con paginación
        Page<Flight> findByOriginCodeAndDestinationCodeAndDepartureTimeBetween(
                        String originCode,
                        String destienationCode,
                        OffsetDateTime from,
                        OffsetDateTime to,
                        Pageable pageable);

        // Filtra por origen/destino (opcionales) y ventana de salida, precargando todas
        // las relaciones
        @Query("""
                        SELECT f FROM Flight f
                        LEFT JOIN FETCH f.airline
                        LEFT JOIN FETCH f.origin
                        LEFT JOIN FETCH f.destination
                        LEFT JOIN FETCH f.tags
                        WHERE (:originCode IS NULL OR f.origin.code = :originCode)
                          AND (:destinationCode IS NULL OR f.destination.code = :destinationCode)
                          AND f.departureTime BETWEEN :from AND :to
                        ORDER BY f.departureTime
                        """)
        List<Flight> findFlightsWithAllAssociations(
                        @Param("originCode") String originCode,
                        @Param("destinationCode") String destinationCode,
                        @Param("from") OffsetDateTime from,
                        @Param("to") OffsetDateTime to);

        // Devuelve vuelos que poseen TODAS las tags indicadas (conjunción lógica)
        @Query(value = """
                        SELECT DISTINCT f.*
                        FROM flights f
                        INNER JOIN flight_tags ft ON f.id = ft.flight_id
                        INNER JOIN tags t ON ft.tag_id = t.id
                        WHERE t.name IN :tagNames
                        GROUP BY f.id, f.number, f.departure_time, f.arrival_time,
                                 f.airline_id, f.origin_airport_id, f.destination_airport_id
                        HAVING COUNT(DISTINCT t.name) = :requiredCount
                        ORDER BY f.departure_time
                        """, nativeQuery = true)
        List<Flight> findFlightsWithAllTags(
                        @Param("tagNames") List<String> tagNames,
                        @Param("requiredCount") long requiredCount);

}