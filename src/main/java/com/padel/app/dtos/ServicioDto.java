package com.padel.app.dtos;

import com.padel.app.entities.enums.TipoFacturacion;

import java.math.BigDecimal;

public record ServicioDto(
        Long id,
        String uuid,
        String nombre,
        String descripcion,
        TipoFacturacion tipoFacturacion,
        BigDecimal precio,
        Integer numeroClasesIncluidas,
        Integer diasCaducidad,
        Boolean activo
) {
}
