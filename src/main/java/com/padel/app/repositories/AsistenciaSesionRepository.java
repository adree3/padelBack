package com.padel.app.repositories;

import com.padel.app.entities.AsistenciaSesion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AsistenciaSesionRepository extends JpaRepository<AsistenciaSesion, Long> {

    @EntityGraph(attributePaths = {"alumno", "sesionClase", "sesionClase.entrenador", "sesionClase.pista"})
    @Query("""
            SELECT a
            FROM AsistenciaSesion a
            JOIN a.sesionClase sc
            WHERE a.id = :asistenciaId
              AND sc.entrenador.id = :entrenadorId
              AND sc.deletedAt IS NULL
              AND a.deletedAt IS NULL
            """)
    Optional<AsistenciaSesion> findActivaPorIdYEntrenador(
            @Param("asistenciaId") Long asistenciaId,
            @Param("entrenadorId") Long entrenadorId
    );

    @Query("""
            SELECT COUNT(a) > 0
            FROM AsistenciaSesion a
            JOIN a.sesionClase sc
            WHERE sc.id = :sesionClaseId
              AND sc.entrenador.id = :entrenadorId
              AND sc.deletedAt IS NULL
              AND sc.estado IN (
                  com.padel.app.entities.enums.EstadoSesion.PROGRAMADA,
                  com.padel.app.entities.enums.EstadoSesion.IMPARTIDA
              )
              AND a.posicionPista = :posicionPista
              AND a.deletedAt IS NULL
            """)
    boolean existePosicionOcupadaEnSesionActiva(
            @Param("sesionClaseId") Long sesionClaseId,
            @Param("entrenadorId") Long entrenadorId,
            @Param("posicionPista") Byte posicionPista
    );

    boolean existsBySesionClaseIdAndAlumnoIdAndDeletedAtIsNull(Long sesionClaseId, Long alumnoId);

    @EntityGraph(attributePaths = {"alumno"})
    @Query("""
            SELECT a
            FROM AsistenciaSesion a
            JOIN a.sesionClase sc
            JOIN a.alumno al
            WHERE sc.id = :sesionClaseId
              AND sc.entrenador.id = :entrenadorId
              AND sc.deletedAt IS NULL
              AND a.deletedAt IS NULL
              AND al.deletedAt IS NULL
            ORDER BY a.posicionPista ASC
            """)
    List<AsistenciaSesion> findActivasPorSesionYEntrenador(
            @Param("sesionClaseId") Long sesionClaseId,
            @Param("entrenadorId") Long entrenadorId
    );

    @EntityGraph(attributePaths = {"alumno"})
    @Query("""
            SELECT a
            FROM AsistenciaSesion a
            JOIN a.sesionClase sc
            JOIN a.alumno al
            WHERE sc.id IN :sesionClaseIds
              AND sc.entrenador.id = :entrenadorId
              AND sc.deletedAt IS NULL
              AND a.deletedAt IS NULL
              AND al.deletedAt IS NULL
            ORDER BY a.posicionPista ASC
            """)
    List<AsistenciaSesion> findActivasPorSesionesYEntrenador(
            @Param("sesionClaseIds") List<Long> sesionClaseIds,
            @Param("entrenadorId") Long entrenadorId
    );
}
