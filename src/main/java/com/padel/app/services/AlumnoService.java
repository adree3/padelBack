package com.padel.app.services;

import com.padel.app.dtos.ActualizarAlumnoRequest;
import com.padel.app.dtos.AlumnoDto;
import com.padel.app.dtos.CrearAlumnoRequest;

import java.util.List;

public interface AlumnoService {

    List<AlumnoDto> listarAlumnos();

    AlumnoDto obtenerAlumnoPorUuid(String uuid);

    AlumnoDto crearAlumno(CrearAlumnoRequest request);

    AlumnoDto actualizarAlumnoPorUuid(String uuid, ActualizarAlumnoRequest request);

    void eliminarAlumnoPorUuid(String uuid);
}
