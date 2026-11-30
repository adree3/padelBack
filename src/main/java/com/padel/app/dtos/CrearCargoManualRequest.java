package com.padel.app.dtos;

import com.padel.app.entities.enums.OrigenCargo;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CrearCargoManualRequest(
        @NotNull(message = "El identificador del alumno es obligatorio")
        Long alumnoId,

        @NotNull(message = "El tipo de origen del cargo es obligatorio")
        OrigenCargo origenTipo,

        @NotBlank(message = "El concepto es obligatorio")
        @Size(max = 255, message = "El concepto no puede superar los 255 caracteres")
        String concepto,

        @NotNull(message = "El importe total es obligatorio")
        @DecimalMin(value = "0.01", message = "El importe total debe ser mayor que 0")
        BigDecimal importeTotal
) {
}
