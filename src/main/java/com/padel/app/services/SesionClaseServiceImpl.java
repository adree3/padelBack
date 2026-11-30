package com.padel.app.services;

import com.padel.app.config.TenantContext;
import com.padel.app.dtos.AsistenciaSesionDto;
import com.padel.app.dtos.CrearSesionClaseRequest;
import com.padel.app.dtos.GenerarSesionesDesdeGrupoRequest;
import com.padel.app.dtos.SesionClaseDto;
import com.padel.app.entities.AsistenciaSesion;
import com.padel.app.entities.Entrenador;
import com.padel.app.entities.GrupoAlumnoFijo;
import com.padel.app.entities.GrupoHorario;
import com.padel.app.entities.Pista;
import com.padel.app.entities.SesionClase;
import com.padel.app.entities.enums.EstadoAsistencia;
import com.padel.app.entities.enums.EstadoSesion;
import com.padel.app.entities.enums.RolSesion;
import com.padel.app.exceptions.NegocioException;
import com.padel.app.mappers.AsistenciaSesionMapper;
import com.padel.app.mappers.SesionClaseMapper;
import com.padel.app.repositories.AsistenciaSesionRepository;
import com.padel.app.repositories.EntrenadorRepository;
import com.padel.app.repositories.GrupoAlumnoFijoRepository;
import com.padel.app.repositories.GrupoHorarioRepository;
import com.padel.app.repositories.PistaRepository;
import com.padel.app.repositories.SesionClaseRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SesionClaseServiceImpl implements SesionClaseService {

    private static final long MAX_DIAS_GENERACION = 366L;

    private final SesionClaseRepository sesionClaseRepository;
    private final AsistenciaSesionRepository asistenciaSesionRepository;
    private final GrupoHorarioRepository grupoHorarioRepository;
    private final GrupoAlumnoFijoRepository grupoAlumnoFijoRepository;
    private final PistaRepository pistaRepository;
    private final EntrenadorRepository entrenadorRepository;
    private final SesionClaseMapper sesionClaseMapper;
    private final AsistenciaSesionMapper asistenciaSesionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<SesionClaseDto> listarSesiones(LocalDate inicio, LocalDate fin) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        if (inicio == null || fin == null || fin.isBefore(inicio)) {
            throw new NegocioException(
                    "El rango de fechas es inválido: la fecha de fin no puede ser anterior a la de inicio",
                    HttpStatus.BAD_REQUEST
            );
        }

        List<SesionClase> sesiones = sesionClaseRepository
                .findByEntrenadorIdAndDeletedAtIsNullAndFechaBetweenOrderByFechaAscHoraInicioAsc(
                        entrenadorId, inicio, fin
                );

        if (sesiones.isEmpty()) {
            return List.of();
        }

        List<Long> sesionIds = sesiones.stream().map(SesionClase::getId).toList();
        Map<Long, List<AsistenciaSesionDto>> asistenciasPorSesion = asistenciaSesionRepository
                .findActivasPorSesionesYEntrenador(sesionIds, entrenadorId)
                .stream()
                .collect(Collectors.groupingBy(
                        a -> a.getSesionClase().getId(),
                        Collectors.mapping(asistenciaSesionMapper::aDto, Collectors.toList())
                ));

        return sesiones.stream()
                .map(sesion -> sesionClaseMapper.aDto(
                        sesion,
                        asistenciasPorSesion.getOrDefault(sesion.getId(), List.of())
                ))
                .toList();
    }

    @Override
    @Transactional
    public SesionClaseDto crearSesionManual(CrearSesionClaseRequest request) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        if (!request.horaFin().isAfter(request.horaInicio())) {
            throw new NegocioException(
                    "La hora de fin debe ser posterior a la hora de inicio",
                    HttpStatus.BAD_REQUEST
            );
        }

        Entrenador entrenador = entrenadorRepository.findByIdAndDeletedAtIsNull(entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Entrenador no encontrado con id: " + entrenadorId));

        Pista pista = pistaRepository.findByIdAndEntrenadorIdAndDeletedAtIsNull(request.pistaId(), entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Pista no encontrada con id: " + request.pistaId()));

        SesionClase sesion = sesionClaseMapper.aEntidad(request);
        sesion.setEntrenador(entrenador);
        sesion.setGrupoHorario(null);
        sesion.setPista(pista);
        sesion.setEstado(EstadoSesion.PROGRAMADA);

        SesionClase sesionGuardada = sesionClaseRepository.save(sesion);
        return sesionClaseMapper.aDto(sesionGuardada, List.of());
    }

    @Override
    @Transactional
    public List<SesionClaseDto> generarSesionesDesdeGrupo(Long grupoId, GenerarSesionesDesdeGrupoRequest request) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        if (request.fechaFin().isBefore(request.fechaInicio())) {
            throw new NegocioException(
                    "La fecha de fin no puede ser anterior a la fecha de inicio",
                    HttpStatus.BAD_REQUEST
            );
        }

        long diasRango = ChronoUnit.DAYS.between(request.fechaInicio(), request.fechaFin());
        if (diasRango > MAX_DIAS_GENERACION) {
            throw new NegocioException(
                    "El rango máximo de generación automática es de " + MAX_DIAS_GENERACION + " días",
                    HttpStatus.BAD_REQUEST
            );
        }

        GrupoHorario grupo = grupoHorarioRepository.findByIdAndEntrenadorIdAndDeletedAtIsNull(grupoId, entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Grupo horario no encontrado con id: " + grupoId));

        Entrenador entrenador = entrenadorRepository.findByIdAndDeletedAtIsNull(entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Entrenador no encontrado con id: " + entrenadorId));

        List<GrupoAlumnoFijo> alumnosFijos = grupoAlumnoFijoRepository
                .findActivosPorGrupoYEntrenador(grupoId, entrenadorId);

        List<SesionClaseDto> sesionesCreadas = new ArrayList<>();

        for (LocalDate fecha = request.fechaInicio(); !fecha.isAfter(request.fechaFin()); fecha = fecha.plusDays(1)) {
            if (fecha.getDayOfWeek().getValue() != grupo.getDiaSemana()) {
                continue;
            }

            if (fecha.isBefore(grupo.getFechaInicioVigencia())
                    || (grupo.getFechaFinVigencia() != null && fecha.isAfter(grupo.getFechaFinVigencia()))) {
                continue;
            }

            if (sesionClaseRepository.existsByGrupoHorarioIdAndFechaAndDeletedAtIsNull(grupoId, fecha)) {
                continue;
            }

            SesionClase nuevaSesion = new SesionClase();
            nuevaSesion.setEntrenador(entrenador);
            nuevaSesion.setGrupoHorario(grupo);
            nuevaSesion.setPista(grupo.getPista());
            nuevaSesion.setFecha(fecha);
            nuevaSesion.setHoraInicio(grupo.getHoraInicio());
            nuevaSesion.setHoraFin(grupo.getHoraFin());
            nuevaSesion.setEstado(EstadoSesion.PROGRAMADA);

            SesionClase sesionGuardada = sesionClaseRepository.save(nuevaSesion);

            List<AsistenciaSesion> asistenciasNuevas = new ArrayList<>(alumnosFijos.size());
            for (GrupoAlumnoFijo fijo : alumnosFijos) {
                AsistenciaSesion asistencia = new AsistenciaSesion();
                asistencia.setSesionClase(sesionGuardada);
                asistencia.setAlumno(fijo.getAlumno());
                asistencia.setPosicionPista(fijo.getPosicionPista());
                asistencia.setRolEnSesion(RolSesion.TITULAR);
                asistencia.setEstadoAsistencia(EstadoAsistencia.CONFIRMADO);
                asistencia.setImporteDevengado(BigDecimal.ZERO);
                asistencia.setGeneraDerechoRecuperacion(Boolean.FALSE);
                asistenciasNuevas.add(asistencia);
            }

            List<AsistenciaSesion> asistenciasGuardadas = asistenciasNuevas.isEmpty()
                    ? List.of()
                    : asistenciaSesionRepository.saveAll(asistenciasNuevas);

            sesionesCreadas.add(sesionClaseMapper.aDto(
                    sesionGuardada,
                    asistenciaSesionMapper.aListaDto(asistenciasGuardadas)
            ));
        }

        return sesionesCreadas;
    }
}
