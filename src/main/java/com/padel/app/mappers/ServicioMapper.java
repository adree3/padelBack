package com.padel.app.mappers;

import com.padel.app.dtos.CrearServicioRequest;
import com.padel.app.dtos.ServicioDto;
import com.padel.app.entities.Servicio;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ServicioMapper {

    ServicioDto aDto(Servicio servicio);

    List<ServicioDto> aListaDto(List<Servicio> servicios);

    Servicio aEntidad(CrearServicioRequest request);
}
