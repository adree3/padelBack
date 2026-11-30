package com.padel.app.services;

import com.padel.app.dtos.BolsaRecuperacionDto;

import java.util.List;

public interface BolsaRecuperacionService {

    List<BolsaRecuperacionDto> listarRecuperacionesPendientes(Long alumnoId);
}
