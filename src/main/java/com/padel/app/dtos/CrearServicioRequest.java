package com.padel.app.dtos;

import com.padel.app.entities.enums.TipoFacturacion;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CrearServicioRequest(
        @NotBlank(message = "El nombre del servicio es obligatorio")
        @Size(max = 150, message = "El nombre del servicio no puede superar los 150 caracteres")
        String nombre,

        String descripcion,

        @NotNull(message = "El tipo de facturación es obligatorio")
        TipoFacturacion tipoFacturacion,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
        BigDecimal precio,

        @Min(value = 1, message = "El número de clases incluidas debe ser al menos 1")
        Integer numeroClasesIncluidas,

        @Min(value = 1, message = "Los días de caducidad deben ser al menos 1")
        Integer diasCaducidad
) {
}
