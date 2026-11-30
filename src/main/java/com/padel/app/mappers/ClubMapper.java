package com.padel.app.mappers;

import com.padel.app.dtos.ClubDto;
import com.padel.app.dtos.CrearClubRequest;
import com.padel.app.entities.Club;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ClubMapper {

    ClubDto aDto(Club club);

    List<ClubDto> aListaDto(List<Club> clubes);

    Club aEntidad(CrearClubRequest request);
}
