package com.padel.app.repositories;

import com.padel.app.entities.BolsaRecuperacion;
import com.padel.app.entities.enums.EstadoRecuperacion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BolsaRecuperacionRepository extends JpaRepository<BolsaRecuperacion, Long> {

    @EntityGraph(attributePaths = {"alumno", "asistenciaOrigen", "asistenciaOrigen.sesionClase"})
    List<BolsaRecuperacion> findByAlumnoIdAndEntrenadorIdAndEstadoAndDeletedAtIsNull(
            Long alumnoId,
            Long entrenadorId,
            EstadoRecuperacion estado
    );

    @EntityGraph(attributePaths = {"alumno", "asistenciaOrigen", "asistenciaOrigen.sesionClase"})
    Optional<BolsaRecuperacion> findByIdAndEntrenadorIdAndDeletedAtIsNull(Long id, Long entrenadorId);

    boolean existsByAsistenciaOrigenIdAndDeletedAtIsNull(Long asistenciaOrigenId);
}
