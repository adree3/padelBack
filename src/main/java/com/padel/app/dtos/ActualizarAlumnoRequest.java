package com.padel.app.dtos;

import com.padel.app.entities.enums.ModalidadPago;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ActualizarAlumnoRequest(
        @NotBlank(message = "El nombre del alumno es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,

        @NotBlank(message = "Los apellidos del alumno son obligatorios")
        @Size(max = 150, message = "Los apellidos no pueden superar los 150 caracteres")
        String apellidos,

        @Size(max = 80, message = "El apodo no puede superar los 80 caracteres")
        String apodo,

        @Size(max = 20, message = "El DNI no puede superar los 20 caracteres")
        String dni,

        @Size(max = 25, message = "El teléfono no puede superar los 25 caracteres")
        String telefono,

        @Email(message = "El formato del email no es válido")
        @Size(max = 150, message = "El email no puede superar los 150 caracteres")
        String email,

        @Size(max = 50, message = "El nivel de juego no puede superar los 50 caracteres")
        String nivelJuego,

        ModalidadPago modalidadPagoDefecto,

        @Size(max = 150, message = "El nombre del pagador habitual no puede superar los 150 caracteres")
        String pagadorHabitualNombre,

        Long responsablePagoId
) {
}
