package com.padel.app.repositories;

import com.padel.app.entities.GrupoAlumnoFijo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GrupoAlumnoFijoRepository extends JpaRepository<GrupoAlumnoFijo, Long> {

    @EntityGraph(attributePaths = {"alumno"})
    @Query("""
            SELECT gaf
            FROM GrupoAlumnoFijo gaf
            JOIN gaf.grupoHorario gh
            JOIN gaf.alumno a
            WHERE gh.id = :grupoHorarioId
              AND gh.entrenador.id = :entrenadorId
              AND gh.deletedAt IS NULL
              AND gaf.deletedAt IS NULL
              AND a.deletedAt IS NULL
            ORDER BY gaf.posicionPista ASC
            """)
    List<GrupoAlumnoFijo> findActivosPorGrupoYEntrenador(
            @Param("grupoHorarioId") Long grupoHorarioId,
            @Param("entrenadorId") Long entrenadorId
    );

    @EntityGraph(attributePaths = {"alumno"})
    @Query("""
            SELECT gaf
            FROM GrupoAlumnoFijo gaf
            JOIN gaf.grupoHorario gh
            JOIN gaf.alumno a
            WHERE gh.id IN :grupoHorarioIds
              AND gh.entrenador.id = :entrenadorId
              AND gh.deletedAt IS NULL
              AND gaf.deletedAt IS NULL
              AND a.deletedAt IS NULL
            ORDER BY gaf.posicionPista ASC
            """)
    List<GrupoAlumnoFijo> findActivosPorGruposYEntrenador(
            @Param("grupoHorarioIds") List<Long> grupoHorarioIds,
            @Param("entrenadorId") Long entrenadorId
    );

    boolean existsByGrupoHorarioIdAndAlumnoIdAndDeletedAtIsNull(Long grupoHorarioId, Long alumnoId);

    boolean existsByGrupoHorarioIdAndPosicionPistaAndDeletedAtIsNull(Long grupoHorarioId, Byte posicionPista);

    boolean existsByGrupoHorarioIdAndPosicionPistaAndIdNotAndDeletedAtIsNull(
            Long grupoHorarioId,
            Byte posicionPista,
            Long id
    );

    long countByGrupoHorarioIdAndDeletedAtIsNull(Long grupoHorarioId);

    @EntityGraph(attributePaths = {"alumno", "grupoHorario"})
    @Query("""
            SELECT gaf
            FROM GrupoAlumnoFijo gaf
            JOIN gaf.grupoHorario gh
            WHERE gaf.id = :asignacionId
              AND gh.id = :grupoHorarioId
              AND gh.entrenador.id = :entrenadorId
              AND gh.deletedAt IS NULL
              AND gaf.deletedAt IS NULL
            """)
    Optional<GrupoAlumnoFijo> findActivoPorIdGrupoYEntrenador(
            @Param("asignacionId") Long asignacionId,
            @Param("grupoHorarioId") Long grupoHorarioId,
            @Param("entrenadorId") Long entrenadorId
    );
}
