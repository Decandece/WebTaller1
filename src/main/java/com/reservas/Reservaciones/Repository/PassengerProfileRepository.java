package com.reservas.Reservaciones.Repository;

import com.reservas.Reservaciones.Entities.PassengerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PassengerProfileRepository extends JpaRepository<PassengerProfile, Long> {

}
