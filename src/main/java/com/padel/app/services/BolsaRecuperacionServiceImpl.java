package com.padel.app.services;

import com.padel.app.config.TenantContext;
import com.padel.app.dtos.BolsaRecuperacionDto;
import com.padel.app.entities.BolsaRecuperacion;
import com.padel.app.entities.enums.EstadoRecuperacion;
import com.padel.app.mappers.BolsaRecuperacionMapper;
import com.padel.app.repositories.AlumnoRepository;
import com.padel.app.repositories.BolsaRecuperacionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BolsaRecuperacionServiceImpl implements BolsaRecuperacionService {

    private final BolsaRecuperacionRepository bolsaRecuperacionRepository;
    private final AlumnoRepository alumnoRepository;
    private final BolsaRecuperacionMapper bolsaRecuperacionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<BolsaRecuperacionDto> listarRecuperacionesPendientes(Long alumnoId) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        alumnoRepository.findByIdAndEntrenadorIdAndDeletedAtIsNull(alumnoId, entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Alumno no encontrado con id: " + alumnoId));

        List<BolsaRecuperacion> bolsas = bolsaRecuperacionRepository
                .findByAlumnoIdAndEntrenadorIdAndEstadoAndDeletedAtIsNull(
                        alumnoId,
                        entrenadorId,
                        EstadoRecuperacion.PENDIENTE
                );
        return bolsaRecuperacionMapper.aListaDto(bolsas);
    }
}
