package com.padel.app.mappers;

import com.padel.app.dtos.CrearPistaRequest;
import com.padel.app.dtos.PistaDto;
import com.padel.app.entities.Pista;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PistaMapper {

    @Mapping(source = "club.id", target = "clubId")
    @Mapping(source = "club.nombre", target = "clubNombre")
    PistaDto aDto(Pista pista);

    List<PistaDto> aListaDto(List<Pista> pistas);

    Pista aEntidad(CrearPistaRequest request);
}
