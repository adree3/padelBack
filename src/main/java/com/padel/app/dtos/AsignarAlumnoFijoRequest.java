package com.padel.app.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AsignarAlumnoFijoRequest(
        @NotNull(message = "El identificador del alumno es obligatorio")
        Long alumnoId,

        @NotNull(message = "La posición en pista es obligatoria")
        @Min(value = 1, message = "La posición en pista debe estar entre 1 y 6")
        @Max(value = 6, message = "La posición en pista debe estar entre 1 y 6")
        Byte posicionPista,

        @DecimalMin(value = "0.00", message = "El precio personalizado no puede ser negativo")
        BigDecimal precioPersonalizado
) {
}
