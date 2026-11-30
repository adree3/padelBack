package com.padel.app.controllers;

import com.padel.app.dtos.CrearPistaRequest;
import com.padel.app.dtos.PistaDto;
import com.padel.app.services.PistaService;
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
@RequestMapping("/api/v1/pistas")
@RequiredArgsConstructor
public class PistaController {

    private final PistaService pistaService;

    @GetMapping
    public ResponseEntity<List<PistaDto>> listarPistas(@RequestParam(required = false) Long clubId) {
        return ResponseEntity.ok(pistaService.listarPistas(clubId));
    }

    @PostMapping
    public ResponseEntity<PistaDto> crearPista(@Valid @RequestBody CrearPistaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pistaService.crearPista(request));
    }
}
