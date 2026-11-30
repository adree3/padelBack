package com.padel.app.dtos;

import com.padel.app.entities.enums.EstadoRecuperacion;

import java.time.LocalDate;

public record BolsaRecuperacionDto(
        Long id,
        String uuid,
        Long alumnoId,
        String alumnoNombre,
        LocalDate fechaCaducidad,
        EstadoRecuperacion estado,
        LocalDate fechaSesionOrigen
) {
}
