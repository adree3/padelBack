package com.padel.app.security;

import com.padel.app.entities.enums.RolUsuario;

public record UsuarioAutenticado(
        Long usuarioId,
        String email,
        RolUsuario rol,
        Long entrenadorId
) {
}
