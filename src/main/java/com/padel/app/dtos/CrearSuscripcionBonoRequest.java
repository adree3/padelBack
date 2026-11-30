package com.padel.app.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CrearSuscripcionBonoRequest(
        @NotNull(message = "El identificador del alumno es obligatorio")
        Long alumnoId,

        @NotNull(message = "El identificador del servicio es obligatorio")
        Long servicioId,

        @NotNull(message = "La fecha de inicio es obligatoria")
        LocalDate fechaInicio,

        @NotNull(message = "El precio acordado es obligatorio")
        @DecimalMin(value = "0.00", message = "El precio acordado no puede ser negativo")
        BigDecimal precioAcordado
) {
}
