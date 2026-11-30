package com.padel.app.services;

import com.padel.app.config.TenantContext;
import com.padel.app.dtos.CrearPistaRequest;
import com.padel.app.dtos.PistaDto;
import com.padel.app.entities.Club;
import com.padel.app.entities.Entrenador;
import com.padel.app.entities.Pista;
import com.padel.app.mappers.PistaMapper;
import com.padel.app.repositories.ClubRepository;
import com.padel.app.repositories.EntrenadorRepository;
import com.padel.app.repositories.PistaRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PistaServiceImpl implements PistaService {

    private final PistaRepository pistaRepository;
    private final ClubRepository clubRepository;
    private final EntrenadorRepository entrenadorRepository;
    private final PistaMapper pistaMapper;

    @Override
    @Transactional(readOnly = true)
    public List<PistaDto> listarPistas(Long clubId) {
        Long entrenadorId = TenantContext.getRequiredTenantId();
        List<Pista> pistas = (clubId != null)
                ? pistaRepository.findByClubIdAndEntrenadorIdAndDeletedAtIsNullOrderByNombreAsc(clubId, entrenadorId)
                : pistaRepository.findByEntrenadorIdAndDeletedAtIsNullOrderByNombreAsc(entrenadorId);
        return pistaMapper.aListaDto(pistas);
    }

    @Override
    @Transactional
    public PistaDto crearPista(CrearPistaRequest request) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        Club club = clubRepository.findByIdAndEntrenadorIdAndDeletedAtIsNull(request.clubId(), entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Club no encontrado con id: " + request.clubId()));

        Entrenador entrenador = entrenadorRepository.findByIdAndDeletedAtIsNull(entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Entrenador no encontrado con id: " + entrenadorId));

        Pista pista = pistaMapper.aEntidad(request);
        pista.setClub(club);
        pista.setEntrenador(entrenador);
        if (pista.getCapacidadMaxima() == null) {
            pista.setCapacidadMaxima(4);
        }

        Pista pistaGuardada = pistaRepository.save(pista);
        return pistaMapper.aDto(pistaGuardada);
    }
}
