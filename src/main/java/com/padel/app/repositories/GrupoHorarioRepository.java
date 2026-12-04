package com.padel.app.repositories;

import com.padel.app.entities.GrupoHorario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GrupoHorarioRepository extends JpaRepository<GrupoHorario, Long> {

    @EntityGraph(attributePaths = {"pista", "pista.club"})
    List<GrupoHorario> findByEntrenadorIdAndDeletedAtIsNullOrderByDiaSemanaAscHoraInicioAsc(Long entrenadorId);

    @EntityGraph(attributePaths = {"pista", "pista.club"})
    Optional<GrupoHorario> findByIdAndEntrenadorIdAndDeletedAtIsNull(Long id, Long entrenadorId);

    @EntityGraph(attributePaths = {"pista"})
    List<GrupoHorario> findByEntrenadorIdAndDiaSemanaAndDeletedAtIsNull(Long entrenadorId, Integer diaSemana);
}
