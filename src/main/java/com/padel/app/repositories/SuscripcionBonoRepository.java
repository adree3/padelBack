package com.padel.app.repositories;

import com.padel.app.entities.SuscripcionBono;
import com.padel.app.entities.enums.EstadoSuscripcion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SuscripcionBonoRepository extends JpaRepository<SuscripcionBono, Long> {

    @EntityGraph(attributePaths = {"servicio", "alumno"})
    List<SuscripcionBono> findByAlumnoIdAndEntrenadorIdAndEstadoAndDeletedAtIsNullOrderByFechaInicioDesc(
            Long alumnoId,
            Long entrenadorId,
            EstadoSuscripcion estado
    );

    @EntityGraph(attributePaths = {"servicio", "alumno"})
    Optional<SuscripcionBono> findByIdAndEntrenadorIdAndDeletedAtIsNull(Long id, Long entrenadorId);
}
