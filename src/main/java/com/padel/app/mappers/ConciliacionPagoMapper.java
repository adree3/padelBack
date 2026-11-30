package com.padel.app.mappers;

import com.padel.app.dtos.ConciliacionPagoDto;
import com.padel.app.entities.ConciliacionPago;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ConciliacionPagoMapper {

    @Mapping(source = "pago.id", target = "pagoId")
    @Mapping(source = "cargoAlumno.id", target = "cargoAlumnoId")
    ConciliacionPagoDto aDto(ConciliacionPago conciliacion);
}
