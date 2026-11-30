package com.padel.app.services;

import com.padel.app.dtos.AlumnoDto;
import com.padel.app.dtos.CrearAlumnoRequest;

import java.util.List;

public interface AlumnoService {

    List<AlumnoDto> listarAlumnos();

    AlumnoDto crearAlumno(CrearAlumnoRequest request);
}
