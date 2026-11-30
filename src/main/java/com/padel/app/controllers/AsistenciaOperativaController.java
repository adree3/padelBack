package com.padel.app.controllers;

import com.padel.app.dtos.AsistenciaSesionDto;
import com.padel.app.dtos.ConsumirRecuperacionRequest;
import com.padel.app.dtos.MarcarFaltaRequest;
import com.padel.app.services.AsistenciaOperativaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/asistencias-operativa")
@RequiredArgsConstructor
public class AsistenciaOperativaController {

    private final AsistenciaOperativaService asistenciaOperativaService;

    @PostMapping("/{id}/marcar-falta")
    public ResponseEntity<AsistenciaSesionDto> marcarFalta(
            @PathVariable Long id,
            @Valid @RequestBody MarcarFaltaRequest request
    ) {
        return ResponseEntity.ok(asistenciaOperativaService.marcarFalta(id, request));
    }

    @PostMapping("/consumir-recuperacion")
    public ResponseEntity<AsistenciaSesionDto> consumirRecuperacion(
            @Valid @RequestBody ConsumirRecuperacionRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(asistenciaOperativaService.consumirRecuperacion(request));
    }
}
