package com.padel.app.dtos;

import com.padel.app.entities.enums.ModalidadPago;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AlumnoDto(
        Long id,
        String uuid,
        String nombre,
        String apellidos,
        String apodo,
        String dni,
        String telefono,
        String email,
        String nivelJuego,
        ModalidadPago modalidadPagoDefecto,
        BigDecimal saldoActual,
        Integer clasesRecuperarDisponibles,
        String pagadorHabitualNombre,
        Long responsablePagoId,
        LocalDateTime createdAt
) {
}
