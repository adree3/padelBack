package com.padel.app.dtos;

import com.padel.app.entities.enums.SuperficiePista;
import com.padel.app.entities.enums.TipoPared;

public record PistaDto(
        Long id,
        String uuid,
        String nombre,
        Boolean esCubierta,
        SuperficiePista superficie,
        TipoPared tipoPared,
        Integer capacidadMaxima,
        Long clubId,
        String clubNombre
) {
}
