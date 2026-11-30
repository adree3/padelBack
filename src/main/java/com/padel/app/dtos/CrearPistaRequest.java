package com.padel.app.dtos;

import com.padel.app.entities.enums.SuperficiePista;
import com.padel.app.entities.enums.TipoPared;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CrearPistaRequest(
        @NotNull(message = "El identificador del club es obligatorio")
        Long clubId,

        @NotBlank(message = "El nombre de la pista es obligatorio")
        @Size(max = 100, message = "El nombre de la pista no puede superar los 100 caracteres")
        String nombre,

        @NotNull(message = "Debe indicar si la pista es cubierta")
        Boolean esCubierta,

        @NotNull(message = "La superficie de la pista es obligatoria")
        SuperficiePista superficie,

        @NotNull(message = "El tipo de pared es obligatorio")
        TipoPared tipoPared,

        @Min(value = 1, message = "La capacidad máxima debe ser al menos 1")
        @Max(value = 6, message = "La capacidad máxima no puede superar 6")
        Integer capacidadMaxima
) {
}
