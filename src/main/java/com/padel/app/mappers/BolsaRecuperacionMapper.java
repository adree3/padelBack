package com.padel.app.mappers;

import com.padel.app.dtos.BolsaRecuperacionDto;
import com.padel.app.entities.Alumno;
import com.padel.app.entities.BolsaRecuperacion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BolsaRecuperacionMapper {

    @Mapping(source = "alumno.id", target = "alumnoId")
    @Mapping(target = "alumnoNombre", expression = "java(formatearNombreAlumno(bolsa.getAlumno()))")
    @Mapping(source = "asistenciaOrigen.sesionClase.fecha", target = "fechaSesionOrigen")
    BolsaRecuperacionDto aDto(BolsaRecuperacion bolsa);

    List<BolsaRecuperacionDto> aListaDto(List<BolsaRecuperacion> bolsas);

    default String formatearNombreAlumno(Alumno alumno) {
        if (alumno == null) {
            return null;
        }
        return (alumno.getNombre() + " " + alumno.getApellidos()).trim();
    }
}
