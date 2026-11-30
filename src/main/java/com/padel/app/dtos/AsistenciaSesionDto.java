package com.padel.app.dtos;

import com.padel.app.entities.enums.EstadoAsistencia;
import com.padel.app.entities.enums.RolSesion;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AsistenciaSesionDto(
        Long id,
        String uuid,
        Long alumnoId,
        String alumnoNombre,
        Byte posicionPista,
        RolSesion rolEnSesion,
        EstadoAsistencia estadoAsistencia,
        LocalDateTime fechaAvisoFalta,
        BigDecimal importeDevengado,
        Boolean generaDerechoRecuperacion
) {
}
