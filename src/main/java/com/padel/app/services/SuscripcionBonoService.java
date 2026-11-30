package com.padel.app.services;

import com.padel.app.dtos.CrearSuscripcionBonoRequest;
import com.padel.app.dtos.SuscripcionBonoDto;

import java.util.List;

public interface SuscripcionBonoService {

    List<SuscripcionBonoDto> listarSuscripcionesActivasPorAlumno(Long alumnoId);

    SuscripcionBonoDto crearSuscripcion(CrearSuscripcionBonoRequest request);
}
