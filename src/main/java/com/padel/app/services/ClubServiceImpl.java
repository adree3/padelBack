package com.padel.app.services;

import com.padel.app.config.TenantContext;
import com.padel.app.dtos.ClubDto;
import com.padel.app.dtos.CrearClubRequest;
import com.padel.app.entities.Club;
import com.padel.app.entities.Entrenador;
import com.padel.app.mappers.ClubMapper;
import com.padel.app.repositories.ClubRepository;
import com.padel.app.repositories.EntrenadorRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClubServiceImpl implements ClubService {

    private final ClubRepository clubRepository;
    private final EntrenadorRepository entrenadorRepository;
    private final ClubMapper clubMapper;

    @Override
    @Transactional(readOnly = true)
    public List<ClubDto> listarClubes() {
        Long entrenadorId = TenantContext.getRequiredTenantId();
        List<Club> clubes = clubRepository.findByEntrenadorIdAndDeletedAtIsNullOrderByNombreAsc(entrenadorId);
        return clubMapper.aListaDto(clubes);
    }

    @Override
    @Transactional
    public ClubDto crearClub(CrearClubRequest request) {
        Long entrenadorId = TenantContext.getRequiredTenantId();
        Entrenador entrenador = entrenadorRepository.findByIdAndDeletedAtIsNull(entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Entrenador no encontrado con id: " + entrenadorId));

        Club club = clubMapper.aEntidad(request);
        club.setEntrenador(entrenador);

        Club clubGuardado = clubRepository.save(club);
        return clubMapper.aDto(clubGuardado);
    }
}
