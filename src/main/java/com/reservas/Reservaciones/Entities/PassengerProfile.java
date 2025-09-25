package com.reservas.Reservaciones.Entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "passenger_profiles")
public class PassengerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;
    private String phone;
    private String countryCode;

    @OneToOne(mappedBy = "profile")
    private Passenger passenger;

}