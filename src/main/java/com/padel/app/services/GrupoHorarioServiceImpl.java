package com.padel.app.services;

import com.padel.app.config.TenantContext;
import com.padel.app.dtos.AsignarAlumnoFijoRequest;
import com.padel.app.dtos.CrearGrupoHorarioRequest;
import com.padel.app.dtos.GrupoAlumnoFijoDto;
import com.padel.app.dtos.GrupoHorarioDto;
import com.padel.app.entities.Alumno;
import com.padel.app.entities.Entrenador;
import com.padel.app.entities.GrupoAlumnoFijo;
import com.padel.app.entities.GrupoHorario;
import com.padel.app.entities.Pista;
import com.padel.app.exceptions.NegocioException;
import com.padel.app.mappers.GrupoAlumnoFijoMapper;
import com.padel.app.mappers.GrupoHorarioMapper;
import com.padel.app.repositories.AlumnoRepository;
import com.padel.app.repositories.EntrenadorRepository;
import com.padel.app.repositories.GrupoAlumnoFijoRepository;
import com.padel.app.repositories.GrupoHorarioRepository;
import com.padel.app.repositories.PistaRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GrupoHorarioServiceImpl implements GrupoHorarioService {

    private final GrupoHorarioRepository grupoHorarioRepository;
    private final GrupoAlumnoFijoRepository grupoAlumnoFijoRepository;
    private final PistaRepository pistaRepository;
    private final AlumnoRepository alumnoRepository;
    private final EntrenadorRepository entrenadorRepository;
    private final GrupoHorarioMapper grupoHorarioMapper;
    private final GrupoAlumnoFijoMapper grupoAlumnoFijoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<GrupoHorarioDto> listarGrupos() {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        List<GrupoHorario> grupos = grupoHorarioRepository
                .findByEntrenadorIdAndDeletedAtIsNullOrderByDiaSemanaAscHoraInicioAsc(entrenadorId);

        if (grupos.isEmpty()) {
            return List.of();
        }

        List<Long> grupoIds = grupos.stream().map(GrupoHorario::getId).toList();
        Map<Long, List<GrupoAlumnoFijoDto>> alumnosPorGrupo = grupoAlumnoFijoRepository
                .findActivosPorGruposYEntrenador(grupoIds, entrenadorId)
                .stream()
                .collect(Collectors.groupingBy(
                        gaf -> gaf.getGrupoHorario().getId(),
                        Collectors.mapping(grupoAlumnoFijoMapper::aDto, Collectors.toList())
                ));

        return grupos.stream()
                .map(grupo -> grupoHorarioMapper.aDto(
                        grupo,
                        alumnosPorGrupo.getOrDefault(grupo.getId(), List.of())
                ))
                .toList();
    }

    @Override
    @Transactional
    public GrupoHorarioDto crearGrupo(CrearGrupoHorarioRequest request) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        if (!request.horaFin().isAfter(request.horaInicio())) {
            throw new NegocioException(
                    "La hora de fin debe ser posterior a la hora de inicio",
                    HttpStatus.BAD_REQUEST
            );
        }
        if (request.fechaFinVigencia() != null && request.fechaFinVigencia().isBefore(request.fechaInicioVigencia())) {
            throw new NegocioException(
                    "La fecha de fin de vigencia no puede ser anterior a la fecha de inicio",
                    HttpStatus.BAD_REQUEST
            );
        }

        Entrenador entrenador = entrenadorRepository.findByIdAndDeletedAtIsNull(entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Entrenador no encontrado con id: " + entrenadorId));

        Pista pista = pistaRepository.findByIdAndEntrenadorIdAndDeletedAtIsNull(request.pistaId(), entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Pista no encontrada con id: " + request.pistaId()));

        int capacidadFinal = request.capacidad() != null ? request.capacidad() : 4;
        if (capacidadFinal > pista.getCapacidadMaxima()) {
            throw new NegocioException(
                    "La capacidad del grupo (" + capacidadFinal
                            + ") supera la capacidad máxima de la pista (" + pista.getCapacidadMaxima() + ")",
                    HttpStatus.BAD_REQUEST
            );
        }

        GrupoHorario grupo = grupoHorarioMapper.aEntidad(request);
        grupo.setEntrenador(entrenador);
        grupo.setPista(pista);
        grupo.setCapacidad(capacidadFinal);

        GrupoHorario grupoGuardado = grupoHorarioRepository.save(grupo);
        return grupoHorarioMapper.aDto(grupoGuardado, List.of());
    }

    @Override
    @Transactional
    public GrupoAlumnoFijoDto asignarAlumnoFijo(Long grupoId, AsignarAlumnoFijoRequest request) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        GrupoHorario grupo = grupoHorarioRepository.findByIdAndEntrenadorIdAndDeletedAtIsNull(grupoId, entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Grupo horario no encontrado con id: " + grupoId));

        Alumno alumno = alumnoRepository.findByIdAndEntrenadorIdAndDeletedAtIsNull(request.alumnoId(), entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Alumno no encontrado con id: " + request.alumnoId()));

        if (request.posicionPista() > grupo.getCapacidad()) {
            throw new NegocioException(
                    "La posición de pista " + request.posicionPista()
                            + " excede la capacidad configurada del grupo (" + grupo.getCapacidad() + ")",
                    HttpStatus.BAD_REQUEST
            );
        }

        if (grupoAlumnoFijoRepository.existsByGrupoHorarioIdAndAlumnoIdAndDeletedAtIsNull(grupoId, alumno.getId())) {
            throw new NegocioException(
                    "El alumno ya está asignado como fijo en este grupo horario",
                    HttpStatus.CONFLICT
            );
        }

        if (grupoAlumnoFijoRepository.existsByGrupoHorarioIdAndPosicionPistaAndDeletedAtIsNull(
                grupoId, request.posicionPista()
        )) {
            throw new NegocioException(
                    "La posición de pista " + request.posicionPista() + " ya está ocupada en este grupo",
                    HttpStatus.CONFLICT
            );
        }

        long alumnosActivos = grupoAlumnoFijoRepository.countByGrupoHorarioIdAndDeletedAtIsNull(grupoId);
        if (alumnosActivos >= grupo.getCapacidad()) {
            throw new NegocioException(
                    "El grupo horario ya ha alcanzado su capacidad máxima (" + grupo.getCapacidad() + " alumnos)",
                    HttpStatus.CONFLICT
            );
        }

        GrupoAlumnoFijo asignacion = new GrupoAlumnoFijo();
        asignacion.setGrupoHorario(grupo);
        asignacion.setAlumno(alumno);
        asignacion.setPosicionPista(request.posicionPista());
        asignacion.setPrecioPersonalizado(request.precioPersonalizado());

        GrupoAlumnoFijo guardada = grupoAlumnoFijoRepository.save(asignacion);
        return grupoAlumnoFijoMapper.aDto(guardada);
    }
}
