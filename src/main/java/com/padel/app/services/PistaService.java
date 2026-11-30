package com.padel.app.services;

import com.padel.app.dtos.CrearPistaRequest;
import com.padel.app.dtos.PistaDto;

import java.util.List;

public interface PistaService {

    List<PistaDto> listarPistas(Long clubId);

    PistaDto crearPista(CrearPistaRequest request);
}
