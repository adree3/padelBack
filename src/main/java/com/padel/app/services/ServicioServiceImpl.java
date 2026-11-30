package com.padel.app.services;

import com.padel.app.config.TenantContext;
import com.padel.app.dtos.CrearServicioRequest;
import com.padel.app.dtos.ServicioDto;
import com.padel.app.entities.Entrenador;
import com.padel.app.entities.Servicio;
import com.padel.app.entities.enums.TipoFacturacion;
import com.padel.app.exceptions.NegocioException;
import com.padel.app.mappers.ServicioMapper;
import com.padel.app.repositories.EntrenadorRepository;
import com.padel.app.repositories.ServicioRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServicioServiceImpl implements ServicioService {

    private final ServicioRepository servicioRepository;
    private final EntrenadorRepository entrenadorRepository;
    private final ServicioMapper servicioMapper;

    @Override
    @Transactional(readOnly = true)
    public List<ServicioDto> listarServicios() {
        Long entrenadorId = TenantContext.getRequiredTenantId();
        List<Servicio> servicios = servicioRepository
                .findByEntrenadorIdAndDeletedAtIsNullOrderByNombreAsc(entrenadorId);
        return servicioMapper.aListaDto(servicios);
    }

    @Override
    @Transactional
    public ServicioDto crearServicio(CrearServicioRequest request) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        if (request.tipoFacturacion() == TipoFacturacion.BONO_CLASES
                && (request.numeroClasesIncluidas() == null || request.numeroClasesIncluidas() <= 0)) {
            throw new NegocioException(
                    "Un servicio de tipo BONO_CLASES debe especificar un número de clases incluidas mayor que 0",
                    HttpStatus.BAD_REQUEST
            );
        }

        Entrenador entrenador = entrenadorRepository.findByIdAndDeletedAtIsNull(entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Entrenador no encontrado con id: " + entrenadorId));

        Servicio servicio = servicioMapper.aEntidad(request);
        servicio.setEntrenador(entrenador);
        servicio.setActivo(Boolean.TRUE);

        Servicio servicioGuardado = servicioRepository.save(servicio);
        return servicioMapper.aDto(servicioGuardado);
    }
}
