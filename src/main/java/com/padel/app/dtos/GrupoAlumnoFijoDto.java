package com.padel.app.dtos;

import java.math.BigDecimal;

public record GrupoAlumnoFijoDto(
        Long id,
        String uuid,
        Long alumnoId,
        String alumnoNombre,
        Byte posicionPista,
        BigDecimal precioPersonalizado
) {
}
