package com.padel.app.mappers;

import com.padel.app.dtos.AlumnoDto;
import com.padel.app.dtos.CrearAlumnoRequest;
import com.padel.app.entities.Alumno;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AlumnoMapper {

    @Mapping(source = "responsablePago.id", target = "responsablePagoId")
    AlumnoDto aDto(Alumno alumno);

    List<AlumnoDto> aListaDto(List<Alumno> alumnos);

    Alumno aEntidad(CrearAlumnoRequest request);
}
