package com.padel.app.mappers;

import com.padel.app.dtos.AsistenciaSesionDto;
import com.padel.app.dtos.CrearSesionClaseRequest;
import com.padel.app.dtos.SesionClaseDto;
import com.padel.app.entities.SesionClase;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SesionClaseMapper {

    @Mapping(source = "sesion.grupoHorario.id", target = "grupoHorarioId")
    @Mapping(source = "sesion.grupoHorario.nombreGrupo", target = "grupoHorarioNombre")
    @Mapping(source = "sesion.pista.id", target = "pistaId")
    @Mapping(source = "sesion.pista.nombre", target = "pistaNombre")
    @Mapping(source = "sesion.pista.club.id", target = "clubId")
    @Mapping(source = "sesion.pista.club.nombre", target = "clubNombre")
    @Mapping(source = "asistencias", target = "asistencias")
    SesionClaseDto aDto(SesionClase sesion, List<AsistenciaSesionDto> asistencias);

    SesionClase aEntidad(CrearSesionClaseRequest request);
}
