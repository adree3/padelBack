package com.padel.app.mappers;

import com.padel.app.dtos.CargoAlumnoDto;
import com.padel.app.entities.Alumno;
import com.padel.app.entities.CargoAlumno;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.math.BigDecimal;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CargoAlumnoMapper {

    @Mapping(source = "alumno.id", target = "alumnoId")
    @Mapping(target = "alumnoNombre", expression = "java(formatearNombreAlumno(cargo.getAlumno()))")
    @Mapping(source = "asistenciaSesion.id", target = "asistenciaSesionId")
    @Mapping(source = "suscripcionBono.id", target = "suscripcionBonoId")
    @Mapping(target = "importePendiente", expression = "java(calcularPendiente(cargo))")
    CargoAlumnoDto aDto(CargoAlumno cargo);

    List<CargoAlumnoDto> aListaDto(List<CargoAlumno> cargos);

    default String formatearNombreAlumno(Alumno alumno) {
        if (alumno == null) {
            return null;
        }
        return (alumno.getNombre() + " " + alumno.getApellidos()).trim();
    }

    default BigDecimal calcularPendiente(CargoAlumno cargo) {
        if (cargo == null || cargo.getImporteTotal() == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal pagado = cargo.getImportePagado() != null ? cargo.getImportePagado() : BigDecimal.ZERO;
        return cargo.getImporteTotal().subtract(pagado).max(BigDecimal.ZERO);
    }
}
