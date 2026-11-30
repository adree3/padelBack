package com.padel.app.mappers;

import com.padel.app.dtos.CrearGrupoHorarioRequest;
import com.padel.app.dtos.GrupoAlumnoFijoDto;
import com.padel.app.dtos.GrupoHorarioDto;
import com.padel.app.entities.GrupoHorario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface GrupoHorarioMapper {

    @Mapping(source = "grupo.pista.id", target = "pistaId")
    @Mapping(source = "grupo.pista.nombre", target = "pistaNombre")
    @Mapping(source = "grupo.pista.club.id", target = "clubId")
    @Mapping(source = "grupo.pista.club.nombre", target = "clubNombre")
    @Mapping(source = "alumnosFijos", target = "alumnosFijos")
    GrupoHorarioDto aDto(GrupoHorario grupo, List<GrupoAlumnoFijoDto> alumnosFijos);

    GrupoHorario aEntidad(CrearGrupoHorarioRequest request);
}
