package com.padel.app.repositories;

import com.padel.app.entities.ConciliacionPago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ConciliacionPagoRepository extends JpaRepository<ConciliacionPago, Long> {

    List<ConciliacionPago> findByPagoId(Long pagoId);

    List<ConciliacionPago> findByCargoAlumnoId(Long cargoAlumnoId);

    @Query("""
            SELECT COALESCE(SUM(c.importeAplicado), 0)
            FROM ConciliacionPago c
            WHERE c.pago.id = :pagoId
            """)
    BigDecimal sumarImporteAplicadoPorPago(@Param("pagoId") Long pagoId);
}
