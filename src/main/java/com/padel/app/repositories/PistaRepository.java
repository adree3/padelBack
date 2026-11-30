package com.padel.app.repositories;

import com.padel.app.entities.Pista;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PistaRepository extends JpaRepository<Pista, Long> {

    @EntityGraph(attributePaths = {"club"})
    List<Pista> findByEntrenadorIdAndDeletedAtIsNullOrderByNombreAsc(Long entrenadorId);

    @EntityGraph(attributePaths = {"club"})
    List<Pista> findByClubIdAndEntrenadorIdAndDeletedAtIsNullOrderByNombreAsc(Long clubId, Long entrenadorId);

    @EntityGraph(attributePaths = {"club"})
    Optional<Pista> findByIdAndEntrenadorIdAndDeletedAtIsNull(Long id, Long entrenadorId);
}
