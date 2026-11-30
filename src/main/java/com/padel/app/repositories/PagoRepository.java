package com.padel.app.repositories;

import com.padel.app.entities.Pago;
import com.padel.app.entities.enums.EstadoPago;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    @EntityGraph(attributePaths = {"alumno"})
    List<Pago> findByEntrenadorIdAndEstadoOrderByFechaPagoDesc(Long entrenadorId, EstadoPago estado);

    @EntityGraph(attributePaths = {"alumno"})
    Optional<Pago> findByIdAndEntrenadorId(Long id, Long entrenadorId);

    @Lock(LockModeType.OPTIMISTIC_FORCE_INCREMENT)
    @EntityGraph(attributePaths = {"alumno"})
    @Query("SELECT p FROM Pago p WHERE p.id = :id AND p.entrenador.id = :entrenadorId")
    Optional<Pago> findParaConciliarByIdAndEntrenadorId(
            @Param("id") Long id,
            @Param("entrenadorId") Long entrenadorId
    );

    boolean existsByReferenciaExternaBanco(String referenciaExternaBanco);
}
