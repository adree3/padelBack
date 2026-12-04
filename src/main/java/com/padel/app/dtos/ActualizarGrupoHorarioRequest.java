package com.padel.app.dtos;

import com.padel.app.entities.enums.ModalidadCobro;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record ActualizarGrupoHorarioRequest(
        @NotNull(message = "El identificador de la pista es obligatorio")
        Long pistaId,

        @NotBlank(message = "El nombre del grupo es obligatorio")
        @Size(max = 150, message = "El nombre del grupo no puede superar los 150 caracteres")
        String nombreGrupo,

        @NotNull(message = "El día de la semana es obligatorio")
        @Min(value = 1, message = "El día de la semana debe estar entre 1 (lunes) y 7 (domingo)")
        @Max(value = 7, message = "El día de la semana debe estar entre 1 (lunes) y 7 (domingo)")
        Integer diaSemana,

        @NotNull(message = "La hora de inicio es obligatoria")
        LocalTime horaInicio,

        @NotNull(message = "La hora de fin es obligatoria")
        LocalTime horaFin,

        @NotNull(message = "La capacidad es obligatoria")
        @Min(value = 1, message = "La capacidad mínima es 1")
        @Max(value = 6, message = "La capacidad máxima es 6")
        Integer capacidad,

        @NotNull(message = "La modalidad de cobro es obligatoria")
        ModalidadCobro modalidadCobro,

        @NotNull(message = "El precio de referencia es obligatorio")
        @DecimalMin(value = "0.00", message = "El precio de referencia no puede ser negativo")
        BigDecimal precioReferencia,

        @NotNull(message = "La fecha de inicio de vigencia es obligatoria")
        LocalDate fechaInicioVigencia,

        LocalDate fechaFinVigencia
) {

    @AssertTrue(message = "La hora de fin debe ser posterior a la hora de inicio")
    public boolean isRangoHorarioValido() {
        if (horaInicio == null || horaFin == null) {
            return true;
        }
        return horaFin.isAfter(horaInicio);
    }

    @AssertTrue(message = "La fecha de fin de vigencia no puede ser anterior a la fecha de inicio")
    public boolean isRangoVigenciaValido() {
        if (fechaInicioVigencia == null || fechaFinVigencia == null) {
            return true;
        }
        return !fechaFinVigencia.isBefore(fechaInicioVigencia);
    }
}
