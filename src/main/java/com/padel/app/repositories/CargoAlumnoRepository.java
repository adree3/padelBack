package com.padel.app.repositories;

import com.padel.app.entities.CargoAlumno;
import com.padel.app.entities.enums.EstadoPagoCargo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CargoAlumnoRepository extends JpaRepository<CargoAlumno, Long> {

    @EntityGraph(attributePaths = {"alumno"})
    List<CargoAlumno> findByAlumnoIdAndEntrenadorIdAndEstadoPagoInAndDeletedAtIsNullOrderByFechaEmisionAsc(
            Long alumnoId,
            Long entrenadorId,
            List<EstadoPagoCargo> estados
    );

    @EntityGraph(attributePaths = {"alumno"})
    Optional<CargoAlumno> findByIdAndEntrenadorIdAndDeletedAtIsNull(Long id, Long entrenadorId);
}
