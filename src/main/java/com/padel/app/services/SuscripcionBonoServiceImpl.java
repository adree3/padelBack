package com.padel.app.services;

import com.padel.app.config.TenantContext;
import com.padel.app.dtos.CrearSuscripcionBonoRequest;
import com.padel.app.dtos.SuscripcionBonoDto;
import com.padel.app.entities.Alumno;
import com.padel.app.entities.Entrenador;
import com.padel.app.entities.Servicio;
import com.padel.app.entities.SuscripcionBono;
import com.padel.app.entities.enums.EstadoSuscripcion;
import com.padel.app.entities.enums.TipoFacturacion;
import com.padel.app.entities.enums.TipoSuscripcion;
import com.padel.app.exceptions.NegocioException;
import com.padel.app.mappers.SuscripcionBonoMapper;
import com.padel.app.repositories.AlumnoRepository;
import com.padel.app.repositories.EntrenadorRepository;
import com.padel.app.repositories.ServicioRepository;
import com.padel.app.repositories.SuscripcionBonoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SuscripcionBonoServiceImpl implements SuscripcionBonoService {

    private final SuscripcionBonoRepository suscripcionBonoRepository;
    private final AlumnoRepository alumnoRepository;
    private final ServicioRepository servicioRepository;
    private final EntrenadorRepository entrenadorRepository;
    private final SuscripcionBonoMapper suscripcionBonoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<SuscripcionBonoDto> listarSuscripcionesActivasPorAlumno(Long alumnoId) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        alumnoRepository.findByIdAndEntrenadorIdAndDeletedAtIsNull(alumnoId, entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Alumno no encontrado con id: " + alumnoId));

        List<SuscripcionBono> suscripciones = suscripcionBonoRepository
                .findByAlumnoIdAndEntrenadorIdAndEstadoAndDeletedAtIsNullOrderByFechaInicioDesc(
                        alumnoId,
                        entrenadorId,
                        EstadoSuscripcion.ACTIVO
                );
        return suscripcionBonoMapper.aListaDto(suscripciones);
    }

    @Override
    @Transactional
    public SuscripcionBonoDto crearSuscripcion(CrearSuscripcionBonoRequest request) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        Entrenador entrenador = entrenadorRepository.findByIdAndDeletedAtIsNull(entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Entrenador no encontrado con id: " + entrenadorId));

        Alumno alumno = alumnoRepository.findByIdAndEntrenadorIdAndDeletedAtIsNull(request.alumnoId(), entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Alumno no encontrado con id: " + request.alumnoId()));

        Servicio servicio = servicioRepository.findByIdAndEntrenadorIdAndDeletedAtIsNull(request.servicioId(), entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Servicio no encontrado con id: " + request.servicioId()));

        if (!Boolean.TRUE.equals(servicio.getActivo())) {
            throw new NegocioException("El servicio seleccionado no está activo", HttpStatus.BAD_REQUEST);
        }

        SuscripcionBono suscripcion = new SuscripcionBono();
        suscripcion.setEntrenador(entrenador);
        suscripcion.setAlumno(alumno);
        suscripcion.setServicio(servicio);
        suscripcion.setPrecioAcordado(request.precioAcordado());
        suscripcion.setFechaInicio(request.fechaInicio());
        suscripcion.setEstado(EstadoSuscripcion.ACTIVO);

        if (servicio.getTipoFacturacion() == TipoFacturacion.BONO_CLASES) {
            if (servicio.getNumeroClasesIncluidas() == null || servicio.getNumeroClasesIncluidas() <= 0) {
                throw new NegocioException(
                        "El servicio de bono no tiene configurado un número válido de clases incluidas",
                        HttpStatus.BAD_REQUEST
                );
            }
            suscripcion.setTipo(TipoSuscripcion.BONO);
            suscripcion.setClasesTotalesBono(servicio.getNumeroClasesIncluidas());
            suscripcion.setClasesRestantesBono(servicio.getNumeroClasesIncluidas());
        } else if (servicio.getTipoFacturacion() == TipoFacturacion.CUOTA_MENSUAL) {
            suscripcion.setTipo(TipoSuscripcion.MENSUALIDAD);
        } else {
            throw new NegocioException(
                    "Solo los servicios de tipo CUOTA_MENSUAL o BONO_CLASES pueden asignarse como suscripción o bono",
                    HttpStatus.BAD_REQUEST
            );
        }

        if (servicio.getDiasCaducidad() != null && servicio.getDiasCaducidad() > 0) {
            LocalDate fechaCaducidad = request.fechaInicio().plusDays(servicio.getDiasCaducidad());
            suscripcion.setFechaFinCaducidad(fechaCaducidad);
        }

        SuscripcionBono guardada = suscripcionBonoRepository.save(suscripcion);
        return suscripcionBonoMapper.aDto(guardada);
    }
}
