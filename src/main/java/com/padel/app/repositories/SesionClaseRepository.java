package com.padel.app.repositories;

import com.padel.app.entities.SesionClase;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SesionClaseRepository extends JpaRepository<SesionClase, Long> {

    @EntityGraph(attributePaths = {"pista", "pista.club", "grupoHorario"})
    List<SesionClase> findByEntrenadorIdAndDeletedAtIsNullAndFechaBetweenOrderByFechaAscHoraInicioAsc(
            Long entrenadorId,
            LocalDate fechaInicio,
            LocalDate fechaFin
    );

    @EntityGraph(attributePaths = {"pista", "pista.club", "grupoHorario"})
    Optional<SesionClase> findByIdAndEntrenadorIdAndDeletedAtIsNull(Long id, Long entrenadorId);

    boolean existsByGrupoHorarioIdAndFechaAndDeletedAtIsNull(Long grupoHorarioId, LocalDate fecha);
}
