package com.padel.app.dtos;

import com.padel.app.entities.enums.EstadoPagoCargo;
import com.padel.app.entities.enums.OrigenCargo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CargoAlumnoDto(
        Long id,
        String uuid,
        Long alumnoId,
        String alumnoNombre,
        OrigenCargo origenTipo,
        Long asistenciaSesionId,
        Long suscripcionBonoId,
        String concepto,
        BigDecimal importeTotal,
        BigDecimal importePagado,
        BigDecimal importePendiente,
        EstadoPagoCargo estadoPago,
        LocalDate fechaEmision
) {
}
