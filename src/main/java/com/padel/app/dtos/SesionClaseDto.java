package com.padel.app.dtos;

import com.padel.app.entities.enums.EstadoSesion;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record SesionClaseDto(
        Long id,
        String uuid,
        Long grupoHorarioId,
        String grupoHorarioNombre,
        Long pistaId,
        String pistaNombre,
        Long clubId,
        String clubNombre,
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        EstadoSesion estado,
        String notas,
        List<AsistenciaSesionDto> asistencias
) {
}
