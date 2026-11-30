package com.padel.app.controllers;

import com.padel.app.dtos.CargoAlumnoDto;
import com.padel.app.dtos.ConciliacionPagoDto;
import com.padel.app.dtos.ConciliarPagoRequest;
import com.padel.app.dtos.CrearCargoManualRequest;
import com.padel.app.dtos.PagoDto;
import com.padel.app.dtos.RegistrarPagoRequest;
import com.padel.app.services.FinanzasService;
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
@RequestMapping("/api/v1/finanzas")
@RequiredArgsConstructor
public class FinanzasController {

    private final FinanzasService finanzasService;

    @GetMapping("/cargos/pendientes")
    public ResponseEntity<List<CargoAlumnoDto>> listarCargosPendientes(@RequestParam Long alumnoId) {
        return ResponseEntity.ok(finanzasService.listarCargosPendientes(alumnoId));
    }

    @PostMapping("/cargos")
    public ResponseEntity<CargoAlumnoDto> crearCargoManual(@Valid @RequestBody CrearCargoManualRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(finanzasService.crearCargoManual(request));
    }

    @GetMapping("/pagos/pendientes")
    public ResponseEntity<List<PagoDto>> listarPagosPendientes() {
        return ResponseEntity.ok(finanzasService.listarPagosPendientes());
    }

    @PostMapping("/pagos")
    public ResponseEntity<PagoDto> registrarPago(@Valid @RequestBody RegistrarPagoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(finanzasService.registrarPago(request));
    }

    @PostMapping("/conciliaciones")
    public ResponseEntity<ConciliacionPagoDto> conciliarPago(@Valid @RequestBody ConciliarPagoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(finanzasService.conciliarPago(request));
    }
}
