package com.reservas.Reservaciones.Repository;

import com.reservas.Reservaciones.Entities.Tag;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {

    // Busca una etiqueta por nombre ("promo", "eco", "red-eye")
    Optional<Tag> findByName(String name);

    // Retorna todas las Tag cuyos nombres estén en la lista dada
    List<Tag> findByNameIn(List<String> names);

}
