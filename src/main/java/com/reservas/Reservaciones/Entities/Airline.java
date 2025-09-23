package com.reservas.Reservaciones.Entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "airlines")
public class Airline {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;
    private String name;

    @OneToMany(mappedBy = "airline")
    private List<Flight> flights;

    public void addFlight(Flight flight) {
        if (this.flights == null) {
            this.flights = new ArrayList<>();
        }
        this.flights.add(flight);
        flight.setAirline(this);
    }

}
