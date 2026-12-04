package com.padel.app.repositories;

import com.padel.app.entities.Alumno;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlumnoRepository extends JpaRepository<Alumno, Long> {

    Optional<Alumno> findByIdAndEntrenadorIdAndDeletedAtIsNull(Long id, Long entrenadorId);

    @EntityGraph(attributePaths = {"responsablePago"})
    Optional<Alumno> findConResponsableByIdAndEntrenadorIdAndDeletedAtIsNull(Long id, Long entrenadorId);

    @EntityGraph(attributePaths = {"responsablePago"})
    Optional<Alumno> findConResponsableByUuidAndEntrenadorIdAndDeletedAtIsNull(String uuid, Long entrenadorId);

    List<Alumno> findByEntrenadorIdAndDeletedAtIsNullOrderByApellidosAscNombreAsc(Long entrenadorId);

    boolean existsByEntrenadorIdAndDniAndDeletedAtIsNull(Long entrenadorId, String dni);

    boolean existsByEntrenadorIdAndDniAndIdNotAndDeletedAtIsNull(Long entrenadorId, String dni, Long id);
}
