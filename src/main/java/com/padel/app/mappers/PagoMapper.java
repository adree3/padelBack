package com.padel.app.mappers;

import com.padel.app.dtos.PagoDto;
import com.padel.app.entities.Alumno;
import com.padel.app.entities.Pago;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PagoMapper {

    @Mapping(source = "alumno.id", target = "alumnoId")
    @Mapping(target = "alumnoNombre", expression = "java(formatearNombreAlumno(pago.getAlumno()))")
    PagoDto aDto(Pago pago);

    List<PagoDto> aListaDto(List<Pago> pagos);

    default String formatearNombreAlumno(Alumno alumno) {
        if (alumno == null) {
            return null;
        }
        return (alumno.getNombre() + " " + alumno.getApellidos()).trim();
    }
}
