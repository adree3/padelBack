package com.padel.app.dtos;

public record ClubDto(
        Long id,
        String uuid,
        String nombre,
        String direccion,
        String colorHex
) {
}
