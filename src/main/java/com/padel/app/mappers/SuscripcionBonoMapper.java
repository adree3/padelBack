package com.padel.app.mappers;

import com.padel.app.dtos.SuscripcionBonoDto;
import com.padel.app.entities.Alumno;
import com.padel.app.entities.SuscripcionBono;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SuscripcionBonoMapper {

    @Mapping(source = "alumno.id", target = "alumnoId")
    @Mapping(target = "alumnoNombre", expression = "java(formatearNombreAlumno(suscripcionBono.getAlumno()))")
    @Mapping(source = "servicio.id", target = "servicioId")
    @Mapping(source = "servicio.nombre", target = "servicioNombre")
    SuscripcionBonoDto aDto(SuscripcionBono suscripcionBono);

    List<SuscripcionBonoDto> aListaDto(List<SuscripcionBono> suscripciones);

    default String formatearNombreAlumno(Alumno alumno) {
        if (alumno == null) {
            return null;
        }
        return (alumno.getNombre() + " " + alumno.getApellidos()).trim();
    }
}
