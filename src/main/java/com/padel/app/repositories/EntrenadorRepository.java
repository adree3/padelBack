package com.padel.app.repositories;

import com.padel.app.entities.Entrenador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EntrenadorRepository extends JpaRepository<Entrenador, Long> {

    Optional<Entrenador> findByIdAndDeletedAtIsNull(Long id);

    Optional<Entrenador> findByUsuarioIdAndDeletedAtIsNull(Long usuarioId);
}
