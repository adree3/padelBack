package com.padel.app.mappers;

import com.padel.app.dtos.AsistenciaSesionDto;
import com.padel.app.entities.Alumno;
import com.padel.app.entities.AsistenciaSesion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AsistenciaSesionMapper {

    @Mapping(source = "alumno.id", target = "alumnoId")
    @Mapping(target = "alumnoNombre", expression = "java(formatearNombreAlumno(asistencia.getAlumno()))")
    AsistenciaSesionDto aDto(AsistenciaSesion asistencia);

    List<AsistenciaSesionDto> aListaDto(List<AsistenciaSesion> asistencias);

    default String formatearNombreAlumno(Alumno alumno) {
        if (alumno == null) {
            return null;
        }
        return (alumno.getNombre() + " " + alumno.getApellidos()).trim();
    }
}
