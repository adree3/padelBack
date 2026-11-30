package com.padel.app.dtos;

import jakarta.validation.constraints.NotNull;

public record MarcarFaltaRequest(
        @NotNull(message = "Debe indicar si la falta genera derecho a recuperación")
        Boolean generaDerechoRecuperacion,

        @NotNull(message = "Debe indicar si la falta fue con aviso")
        Boolean conAviso
) {
}
