package com.padel.app.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CrearClubRequest(
        @NotBlank(message = "El nombre del club es obligatorio")
        @Size(max = 150, message = "El nombre del club no puede superar los 150 caracteres")
        String nombre,

        @Size(max = 255, message = "La dirección no puede superar los 255 caracteres")
        String direccion,

        String notas,

        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "El color debe tener formato hexadecimal #RRGGBB")
        String colorHex
) {
}
