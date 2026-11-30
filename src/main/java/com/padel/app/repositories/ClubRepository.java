package com.padel.app.repositories;

import com.padel.app.entities.Club;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClubRepository extends JpaRepository<Club, Long> {

    List<Club> findByEntrenadorIdAndDeletedAtIsNullOrderByNombreAsc(Long entrenadorId);

    Optional<Club> findByIdAndEntrenadorIdAndDeletedAtIsNull(Long id, Long entrenadorId);
}
