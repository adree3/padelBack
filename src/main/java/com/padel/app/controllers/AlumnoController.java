package com.padel.app.controllers;

import com.padel.app.dtos.ActualizarAlumnoRequest;
import com.padel.app.dtos.AlumnoDto;
import com.padel.app.dtos.CrearAlumnoRequest;
import com.padel.app.services.AlumnoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/alumnos")
@RequiredArgsConstructor
public class AlumnoController {

    private final AlumnoService alumnoService;

    @GetMapping
    public ResponseEntity<List<AlumnoDto>> listarAlumnos() {
        return ResponseEntity.ok(alumnoService.listarAlumnos());
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<AlumnoDto> obtenerAlumnoPorUuid(@PathVariable String uuid) {
        return ResponseEntity.ok(alumnoService.obtenerAlumnoPorUuid(uuid));
    }

    @PostMapping
    public ResponseEntity<AlumnoDto> crearAlumno(@Valid @RequestBody CrearAlumnoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(alumnoService.crearAlumno(request));
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<AlumnoDto> actualizarAlumno(
            @PathVariable String uuid,
            @Valid @RequestBody ActualizarAlumnoRequest request
    ) {
        return ResponseEntity.ok(alumnoService.actualizarAlumnoPorUuid(uuid, request));
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<Void> eliminarAlumno(@PathVariable String uuid) {
        alumnoService.eliminarAlumnoPorUuid(uuid);
        return ResponseEntity.noContent().build();
    }
}
