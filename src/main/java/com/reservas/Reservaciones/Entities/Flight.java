package com.reservas.Reservaciones.Entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "flights")
public class Flight {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;
    private String number;
    private OffsetDateTime departureTime;
    private OffsetDateTime arrivalTime;

    @ManyToOne
    @JoinColumn(name = "airline_id", referencedColumnName = "id", nullable = false)
    private Airline airline;

    @ManyToOne
    @JoinColumn(name = "origin_airport_id", referencedColumnName = "id", nullable = false)
    private Airport origin;

    @ManyToOne
    @JoinColumn(name = "destination_airport_id", referencedColumnName = "id", nullable = false)
    private Airport destination;

    @ManyToMany
    @JoinTable(name = "flight_tags", joinColumns = @JoinColumn(name = "flight_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<Tag> tags;

    @OneToMany(mappedBy = "flight")
    private List<SeatInventory> seatInventories;

    public void addTag(Tag tag) {
        if (this.tags == null) {
            this.tags = new java.util.HashSet<>();
        }
        this.tags.add(tag);
        if (tag.getFlights() == null) {
            tag.setFlights(new java.util.HashSet<>());
        }
        tag.getFlights().add(this);
    }

}
