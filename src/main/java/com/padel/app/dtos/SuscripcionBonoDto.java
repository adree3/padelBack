package com.padel.app.dtos;

import com.padel.app.entities.enums.EstadoSuscripcion;
import com.padel.app.entities.enums.TipoSuscripcion;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SuscripcionBonoDto(
        Long id,
        String uuid,
        Long alumnoId,
        String alumnoNombre,
        Long servicioId,
        String servicioNombre,
        TipoSuscripcion tipo,
        BigDecimal precioAcordado,
        Integer clasesTotalesBono,
        Integer clasesRestantesBono,
        LocalDate fechaInicio,
        LocalDate fechaFinCaducidad,
        EstadoSuscripcion estado
) {
}
