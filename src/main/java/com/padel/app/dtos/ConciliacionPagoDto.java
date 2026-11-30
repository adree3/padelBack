package com.padel.app.dtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ConciliacionPagoDto(
        Long id,
        Long pagoId,
        Long cargoAlumnoId,
        BigDecimal importeAplicado,
        LocalDateTime createdAt
) {
}
