package com.padel.app.controllers;

import com.padel.app.dtos.ClubDto;
import com.padel.app.dtos.CrearClubRequest;
import com.padel.app.services.ClubService;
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
@RequestMapping("/api/v1/clubes")
@RequiredArgsConstructor
public class ClubController {

    private final ClubService clubService;

    @GetMapping
    public ResponseEntity<List<ClubDto>> listarClubes() {
        return ResponseEntity.ok(clubService.listarClubes());
    }

    @PostMapping
    public ResponseEntity<ClubDto> crearClub(@Valid @RequestBody CrearClubRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clubService.crearClub(request));
    }
}
