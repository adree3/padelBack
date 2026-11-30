package com.padel.app.controllers;

import com.padel.app.dtos.CrearSuscripcionBonoRequest;
import com.padel.app.dtos.SuscripcionBonoDto;
import com.padel.app.services.SuscripcionBonoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/suscripciones-bonos")
@RequiredArgsConstructor
public class SuscripcionBonoController {

    private final SuscripcionBonoService suscripcionBonoService;

    @GetMapping
    public ResponseEntity<List<SuscripcionBonoDto>> listarSuscripcionesActivas(@RequestParam Long alumnoId) {
        return ResponseEntity.ok(suscripcionBonoService.listarSuscripcionesActivasPorAlumno(alumnoId));
    }

    @PostMapping
    public ResponseEntity<SuscripcionBonoDto> crearSuscripcion(
            @Valid @RequestBody CrearSuscripcionBonoRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(suscripcionBonoService.crearSuscripcion(request));
    }
}
