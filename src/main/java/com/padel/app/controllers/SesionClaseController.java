package com.padel.app.controllers;

import com.padel.app.dtos.CrearSesionClaseRequest;
import com.padel.app.dtos.GenerarSesionesDesdeGrupoRequest;
import com.padel.app.dtos.SesionClaseDto;
import com.padel.app.services.SesionClaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/sesiones-clase")
@RequiredArgsConstructor
public class SesionClaseController {

    private final SesionClaseService sesionClaseService;

    @GetMapping
    public ResponseEntity<List<SesionClaseDto>> listarSesiones(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin
    ) {
        return ResponseEntity.ok(sesionClaseService.listarSesiones(inicio, fin));
    }

    @PostMapping
    public ResponseEntity<SesionClaseDto> crearSesionManual(@Valid @RequestBody CrearSesionClaseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sesionClaseService.crearSesionManual(request));
    }

    @PostMapping("/generar-desde-grupo")
    public ResponseEntity<List<SesionClaseDto>> generarSesionesDesdeGrupo(
            @Valid @RequestBody GenerarSesionesDesdeGrupoRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sesionClaseService.generarSesionesDesdeGrupo(request.grupoHorarioId(), request));
    }
}
