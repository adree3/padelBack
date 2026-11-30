package com.padel.app.dtos;

import com.padel.app.entities.enums.MetodoPago;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RegistrarPagoRequest(
        @NotNull(message = "El método de pago es obligatorio")
        MetodoPago metodoPago,

        @NotNull(message = "El importe del pago es obligatorio")
        @DecimalMin(value = "0.01", message = "El importe del pago debe ser mayor que 0")
        BigDecimal importe,

        @NotNull(message = "La fecha de pago es obligatoria")
        LocalDateTime fechaPago,

        @Size(max = 150, message = "El nombre del ordenante no puede superar los 150 caracteres")
        String nombreOrdenanteBanco,

        Long alumnoId,

        @Size(max = 120, message = "La referencia externa bancaria no puede superar los 120 caracteres")
        String referenciaExternaBanco
) {
}
