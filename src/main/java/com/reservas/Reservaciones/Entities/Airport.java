package com.reservas.Reservaciones.Entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "airports")
public class Airport {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;
    private String name;
    private String city;

    @OneToMany(mappedBy = "origin")
    private List<Flight> departingFlights;

    @OneToMany(mappedBy = "destination")
    private List<Flight> arrivingFlights;

}
