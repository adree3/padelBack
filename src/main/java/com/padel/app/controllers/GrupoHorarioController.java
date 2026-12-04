package com.padel.app.controllers;

import com.padel.app.dtos.ActualizarAlumnoFijoRequest;
import com.padel.app.dtos.ActualizarGrupoHorarioRequest;
import com.padel.app.dtos.AsignarAlumnoFijoRequest;
import com.padel.app.dtos.CrearGrupoHorarioRequest;
import com.padel.app.dtos.GrupoAlumnoFijoDto;
import com.padel.app.dtos.GrupoHorarioDto;
import com.padel.app.services.GrupoHorarioService;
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
@RequestMapping("/api/v1/grupos-horarios")
@RequiredArgsConstructor
public class GrupoHorarioController {

    private final GrupoHorarioService grupoHorarioService;

    @GetMapping
    public ResponseEntity<List<GrupoHorarioDto>> listarGrupos() {
        return ResponseEntity.ok(grupoHorarioService.listarGrupos());
    }

    @PostMapping
    public ResponseEntity<GrupoHorarioDto> crearGrupo(@Valid @RequestBody CrearGrupoHorarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(grupoHorarioService.crearGrupo(request));
    }

    @PutMapping("/{grupoId}")
    public ResponseEntity<GrupoHorarioDto> actualizarGrupo(
            @PathVariable Long grupoId,
            @Valid @RequestBody ActualizarGrupoHorarioRequest request
    ) {
        return ResponseEntity.ok(grupoHorarioService.actualizarGrupo(grupoId, request));
    }

    @DeleteMapping("/{grupoId}")
    public ResponseEntity<Void> eliminarGrupo(@PathVariable Long grupoId) {
        grupoHorarioService.eliminarGrupo(grupoId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{grupoId}/alumnos-fijos")
    public ResponseEntity<GrupoAlumnoFijoDto> asignarAlumnoFijo(
            @PathVariable Long grupoId,
            @Valid @RequestBody AsignarAlumnoFijoRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(grupoHorarioService.asignarAlumnoFijo(grupoId, request));
    }

    @PutMapping("/{grupoId}/alumnos-fijos/{asignacionId}")
    public ResponseEntity<GrupoAlumnoFijoDto> actualizarAlumnoFijo(
            @PathVariable Long grupoId,
            @PathVariable Long asignacionId,
            @Valid @RequestBody ActualizarAlumnoFijoRequest request
    ) {
        return ResponseEntity.ok(grupoHorarioService.actualizarAlumnoFijo(grupoId, asignacionId, request));
    }

    @DeleteMapping("/{grupoId}/alumnos-fijos/{asignacionId}")
    public ResponseEntity<Void> eliminarAlumnoFijo(
            @PathVariable Long grupoId,
            @PathVariable Long asignacionId
    ) {
        grupoHorarioService.eliminarAlumnoFijo(grupoId, asignacionId);
        return ResponseEntity.noContent().build();
    }
}
