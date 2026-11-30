package com.padel.app.services;

import com.padel.app.dtos.AsignarAlumnoFijoRequest;
import com.padel.app.dtos.CrearGrupoHorarioRequest;
import com.padel.app.dtos.GrupoAlumnoFijoDto;
import com.padel.app.dtos.GrupoHorarioDto;

import java.util.List;

public interface GrupoHorarioService {

    List<GrupoHorarioDto> listarGrupos();

    GrupoHorarioDto crearGrupo(CrearGrupoHorarioRequest request);

    GrupoAlumnoFijoDto asignarAlumnoFijo(Long grupoId, AsignarAlumnoFijoRequest request);
}
