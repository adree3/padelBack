package com.padel.app.services;

import com.padel.app.dtos.CrearSesionClaseRequest;
import com.padel.app.dtos.GenerarSesionesDesdeGrupoRequest;
import com.padel.app.dtos.SesionClaseDto;

import java.time.LocalDate;
import java.util.List;

public interface SesionClaseService {

    List<SesionClaseDto> listarSesiones(LocalDate inicio, LocalDate fin);

    SesionClaseDto crearSesionManual(CrearSesionClaseRequest request);

    List<SesionClaseDto> generarSesionesDesdeGrupo(Long grupoId, GenerarSesionesDesdeGrupoRequest request);
}
