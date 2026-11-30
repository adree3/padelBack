package com.padel.app.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ConciliarPagoRequest(
        @NotNull(message = "El identificador del pago es obligatorio")
        Long pagoId,

        @NotNull(message = "El identificador del cargo de alumno es obligatorio")
        Long cargoAlumnoId,

        @NotNull(message = "El importe aplicado es obligatorio")
        @DecimalMin(value = "0.01", message = "El importe aplicado debe ser mayor que 0")
        BigDecimal importeAplicado
) {
}
