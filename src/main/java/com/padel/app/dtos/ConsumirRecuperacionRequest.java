package com.padel.app.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ConsumirRecuperacionRequest(
        @NotNull(message = "El identificador de la bolsa de recuperación es obligatorio")
        Long bolsaRecuperacionId,

        @NotNull(message = "El identificador de la sesión de clase destino es obligatorio")
        Long sesionClaseDestinoId,

        @NotNull(message = "La posición en pista es obligatoria")
        @Min(value = 1, message = "La posición en pista debe estar entre 1 y 6")
        @Max(value = 6, message = "La posición en pista debe estar entre 1 y 6")
        Byte posicionPista
) {
}
