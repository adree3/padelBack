package com.padel.app.dtos;

import com.padel.app.entities.enums.EstadoPago;
import com.padel.app.entities.enums.MetodoPago;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoDto(
        Long id,
        String uuid,
        Long alumnoId,
        String alumnoNombre,
        MetodoPago metodoPago,
        BigDecimal importe,
        LocalDateTime fechaPago,
        EstadoPago estado,
        String nombreOrdenanteBanco,
        String referenciaExternaBanco
) {
}
