package com.padel.app.repositories;

import com.padel.app.entities.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServicioRepository extends JpaRepository<Servicio, Long> {

    Optional<Servicio> findByIdAndEntrenadorIdAndDeletedAtIsNull(Long id, Long entrenadorId);

    List<Servicio> findByEntrenadorIdAndDeletedAtIsNullOrderByNombreAsc(Long entrenadorId);
}
