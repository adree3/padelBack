package com.padel.app.controllers;

import com.padel.app.dtos.CrearServicioRequest;
import com.padel.app.dtos.ServicioDto;
import com.padel.app.services.ServicioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/servicios")
@RequiredArgsConstructor
public class ServicioController {

    private final ServicioService servicioService;

    @GetMapping
    public ResponseEntity<List<ServicioDto>> listarServicios() {
        return ResponseEntity.ok(servicioService.listarServicios());
    }

    @PostMapping
    public ResponseEntity<ServicioDto> crearServicio(@Valid @RequestBody CrearServicioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioService.crearServicio(request));
    }
}
