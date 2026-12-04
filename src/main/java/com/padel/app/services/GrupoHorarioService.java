package com.padel.app.services;

import com.padel.app.dtos.ActualizarAlumnoFijoRequest;
import com.padel.app.dtos.ActualizarGrupoHorarioRequest;
import com.padel.app.dtos.AsignarAlumnoFijoRequest;
import com.padel.app.dtos.CrearGrupoHorarioRequest;
import com.padel.app.dtos.GrupoAlumnoFijoDto;
import com.padel.app.dtos.GrupoHorarioDto;

import java.util.List;

public interface GrupoHorarioService {

    List<GrupoHorarioDto> listarGrupos();

    GrupoHorarioDto crearGrupo(CrearGrupoHorarioRequest request);

    GrupoHorarioDto actualizarGrupo(Long grupoId, ActualizarGrupoHorarioRequest request);

    void eliminarGrupo(Long grupoId);

    GrupoAlumnoFijoDto asignarAlumnoFijo(Long grupoId, AsignarAlumnoFijoRequest request);

    GrupoAlumnoFijoDto actualizarAlumnoFijo(
            Long grupoId,
            Long asignacionId,
            ActualizarAlumnoFijoRequest request
    );

    void eliminarAlumnoFijo(Long grupoId, Long asignacionId);
}
