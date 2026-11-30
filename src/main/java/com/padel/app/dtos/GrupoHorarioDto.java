package com.padel.app.dtos;

import com.padel.app.entities.enums.ModalidadCobro;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record GrupoHorarioDto(
        Long id,
        String uuid,
        String nombreGrupo,
        Long pistaId,
        String pistaNombre,
        Long clubId,
        String clubNombre,
        Integer diaSemana,
        LocalTime horaInicio,
        LocalTime horaFin,
        Integer capacidad,
        ModalidadCobro modalidadCobro,
        BigDecimal precioReferencia,
        LocalDate fechaInicioVigencia,
        LocalDate fechaFinVigencia,
        List<GrupoAlumnoFijoDto> alumnosFijos
) {
}
