package com.padel.app.controllers;

import com.padel.app.dtos.BolsaRecuperacionDto;
import com.padel.app.services.BolsaRecuperacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bolsa-recuperaciones")
@RequiredArgsConstructor
public class BolsaRecuperacionController {

    private final BolsaRecuperacionService bolsaRecuperacionService;

    @GetMapping
    public ResponseEntity<List<BolsaRecuperacionDto>> listarRecuperacionesPendientes(@RequestParam Long alumnoId) {
        return ResponseEntity.ok(bolsaRecuperacionService.listarRecuperacionesPendientes(alumnoId));
    }
}
