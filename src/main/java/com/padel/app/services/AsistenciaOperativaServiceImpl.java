package com.padel.app.services;

import com.padel.app.config.TenantContext;
import com.padel.app.dtos.AsistenciaSesionDto;
import com.padel.app.dtos.ConsumirRecuperacionRequest;
import com.padel.app.dtos.MarcarFaltaRequest;
import com.padel.app.entities.Alumno;
import com.padel.app.entities.AsistenciaSesion;
import com.padel.app.entities.BolsaRecuperacion;
import com.padel.app.entities.SesionClase;
import com.padel.app.entities.enums.EstadoAsistencia;
import com.padel.app.entities.enums.EstadoRecuperacion;
import com.padel.app.entities.enums.EstadoSesion;
import com.padel.app.entities.enums.RolSesion;
import com.padel.app.exceptions.NegocioException;
import com.padel.app.mappers.AsistenciaSesionMapper;
import com.padel.app.repositories.AsistenciaSesionRepository;
import com.padel.app.repositories.BolsaRecuperacionRepository;
import com.padel.app.repositories.SesionClaseRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AsistenciaOperativaServiceImpl implements AsistenciaOperativaService {

    private static final int DIAS_CADUCIDAD_RECUPERACION_DEFECTO = 30;

    private final AsistenciaSesionRepository asistenciaSesionRepository;
    private final BolsaRecuperacionRepository bolsaRecuperacionRepository;
    private final SesionClaseRepository sesionClaseRepository;
    private final AsistenciaSesionMapper asistenciaSesionMapper;

    @Override
    @Transactional
    public AsistenciaSesionDto marcarFalta(Long asistenciaId, MarcarFaltaRequest request) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        AsistenciaSesion asistencia = asistenciaSesionRepository
                .findActivaPorIdYEntrenador(asistenciaId, entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Asistencia no encontrada con id: " + asistenciaId));

        EstadoAsistencia nuevoEstado = Boolean.TRUE.equals(request.conAviso())
                ? EstadoAsistencia.FALTA_CON_AVISO
                : EstadoAsistencia.FALTA_SIN_AVISO;

        asistencia.setEstadoAsistencia(nuevoEstado);
        asistencia.setFechaAvisoFalta(LocalDateTime.now());
        asistencia.setGeneraDerechoRecuperacion(request.generaDerechoRecuperacion());

        if (Boolean.TRUE.equals(request.generaDerechoRecuperacion())) {
            if (bolsaRecuperacionRepository.existsByAsistenciaOrigenIdAndDeletedAtIsNull(asistencia.getId())) {
                throw new NegocioException(
                        "Esta asistencia ya tiene una bolsa de recuperación generada",
                        HttpStatus.CONFLICT
                );
            }

            Alumno alumno = asistencia.getAlumno();

            BolsaRecuperacion bolsa = new BolsaRecuperacion();
            bolsa.setEntrenador(asistencia.getSesionClase().getEntrenador());
            bolsa.setAlumno(alumno);
            bolsa.setAsistenciaOrigen(asistencia);
            bolsa.setEstado(EstadoRecuperacion.PENDIENTE);
            bolsa.setFechaCaducidad(LocalDate.now().plusDays(DIAS_CADUCIDAD_RECUPERACION_DEFECTO));
            bolsaRecuperacionRepository.save(bolsa);

            int disponibles = alumno.getClasesRecuperarDisponibles() != null
                    ? alumno.getClasesRecuperarDisponibles()
                    : 0;
            alumno.setClasesRecuperarDisponibles(disponibles + 1);
        }

        AsistenciaSesion guardada = asistenciaSesionRepository.save(asistencia);
        return asistenciaSesionMapper.aDto(guardada);
    }

    @Override
    @Transactional
    public AsistenciaSesionDto consumirRecuperacion(ConsumirRecuperacionRequest request) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        BolsaRecuperacion bolsa = bolsaRecuperacionRepository
                .findByIdAndEntrenadorIdAndDeletedAtIsNull(request.bolsaRecuperacionId(), entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Bolsa de recuperación no encontrada con id: " + request.bolsaRecuperacionId()
                ));

        if (bolsa.getEstado() != EstadoRecuperacion.PENDIENTE) {
            throw new NegocioException(
                    "La bolsa de recuperación no está en estado PENDIENTE (estado actual: " + bolsa.getEstado() + ")",
                    HttpStatus.CONFLICT
            );
        }

        if (bolsa.getFechaCaducidad() != null && bolsa.getFechaCaducidad().isBefore(LocalDate.now())) {
            throw new NegocioException(
                    "La bolsa de recuperación caducó el " + bolsa.getFechaCaducidad(),
                    HttpStatus.BAD_REQUEST
            );
        }

        SesionClase sesionDestino = sesionClaseRepository
                .findByIdAndEntrenadorIdAndDeletedAtIsNull(request.sesionClaseDestinoId(), entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Sesión de clase destino no encontrada con id: " + request.sesionClaseDestinoId()
                ));

        if (sesionDestino.getEstado() != EstadoSesion.PROGRAMADA) {
            throw new NegocioException(
                    "Solo se puede consumir una recuperación en una sesión con estado PROGRAMADA",
                    HttpStatus.BAD_REQUEST
            );
        }

        int capacidadPista = sesionDestino.getPista().getCapacidadMaxima();
        if (request.posicionPista() > capacidadPista) {
            throw new NegocioException(
                    "La posición de pista " + request.posicionPista()
                            + " excede la capacidad máxima de la pista (" + capacidadPista + ")",
                    HttpStatus.BAD_REQUEST
            );
        }

        Alumno alumno = bolsa.getAlumno();

        if (asistenciaSesionRepository.existsBySesionClaseIdAndAlumnoIdAndDeletedAtIsNull(
                sesionDestino.getId(), alumno.getId()
        )) {
            throw new NegocioException(
                    "El alumno ya está registrado en la sesión de clase destino",
                    HttpStatus.CONFLICT
            );
        }

        if (asistenciaSesionRepository.existePosicionOcupadaEnSesionActiva(
                sesionDestino.getId(), entrenadorId, request.posicionPista()
        )) {
            throw new NegocioException(
                    "La posición de pista " + request.posicionPista() + " ya está ocupada en la sesión destino",
                    HttpStatus.CONFLICT
            );
        }

        AsistenciaSesion nuevaAsistencia = new AsistenciaSesion();
        nuevaAsistencia.setSesionClase(sesionDestino);
        nuevaAsistencia.setAlumno(alumno);
        nuevaAsistencia.setPosicionPista(request.posicionPista());
        nuevaAsistencia.setRolEnSesion(RolSesion.RECUPERACION);
        nuevaAsistencia.setEstadoAsistencia(EstadoAsistencia.CONFIRMADO);
        nuevaAsistencia.setImporteDevengado(BigDecimal.ZERO);
        nuevaAsistencia.setGeneraDerechoRecuperacion(Boolean.FALSE);

        AsistenciaSesion asistenciaGuardada = asistenciaSesionRepository.save(nuevaAsistencia);

        bolsa.setEstado(EstadoRecuperacion.CONSUMIDA);
        bolsa.setAsistenciaConsumo(asistenciaGuardada);
        bolsaRecuperacionRepository.save(bolsa);

        int disponibles = alumno.getClasesRecuperarDisponibles() != null
                ? alumno.getClasesRecuperarDisponibles()
                : 0;
        alumno.setClasesRecuperarDisponibles(Math.max(0, disponibles - 1));

        return asistenciaSesionMapper.aDto(asistenciaGuardada);
    }
}
