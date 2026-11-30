package com.padel.app.mappers;

import com.padel.app.dtos.GrupoAlumnoFijoDto;
import com.padel.app.entities.Alumno;
import com.padel.app.entities.GrupoAlumnoFijo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface GrupoAlumnoFijoMapper {

    @Mapping(source = "alumno.id", target = "alumnoId")
    @Mapping(target = "alumnoNombre", expression = "java(formatearNombreAlumno(grupoAlumnoFijo.getAlumno()))")
    GrupoAlumnoFijoDto aDto(GrupoAlumnoFijo grupoAlumnoFijo);

    List<GrupoAlumnoFijoDto> aListaDto(List<GrupoAlumnoFijo> alumnosFijos);

    default String formatearNombreAlumno(Alumno alumno) {
        if (alumno == null) {
            return null;
        }
        return (alumno.getNombre() + " " + alumno.getApellidos()).trim();
    }
}
