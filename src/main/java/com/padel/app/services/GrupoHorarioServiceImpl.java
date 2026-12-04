package com.padel.app.services;

import com.padel.app.config.TenantContext;
import com.padel.app.dtos.ActualizarAlumnoFijoRequest;
import com.padel.app.dtos.ActualizarGrupoHorarioRequest;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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

        validarRangosTemporales(
                request.horaInicio(),
                request.horaFin(),
                request.fechaInicioVigencia(),
                request.fechaFinVigencia()
        );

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

        validarSinSolapamientoHorario(
                entrenadorId,
                request.pistaId(),
                request.diaSemana(),
                request.horaInicio(),
                request.horaFin(),
                request.fechaInicioVigencia(),
                request.fechaFinVigencia(),
                null
        );

        GrupoHorario grupo = grupoHorarioMapper.aEntidad(request);
        grupo.setEntrenador(entrenador);
        grupo.setPista(pista);
        grupo.setCapacidad(capacidadFinal);

        GrupoHorario grupoGuardado = grupoHorarioRepository.save(grupo);
        return grupoHorarioMapper.aDto(grupoGuardado, List.of());
    }

    @Override
    @Transactional
    public GrupoHorarioDto actualizarGrupo(Long grupoId, ActualizarGrupoHorarioRequest request) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        validarRangosTemporales(
                request.horaInicio(),
                request.horaFin(),
                request.fechaInicioVigencia(),
                request.fechaFinVigencia()
        );

        GrupoHorario grupo = grupoHorarioRepository.findByIdAndEntrenadorIdAndDeletedAtIsNull(grupoId, entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Grupo horario no encontrado con id: " + grupoId));

        Pista pista = pistaRepository.findByIdAndEntrenadorIdAndDeletedAtIsNull(request.pistaId(), entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Pista no encontrada con id: " + request.pistaId()));

        int capacidadFinal = request.capacidad();
        if (capacidadFinal > pista.getCapacidadMaxima()) {
            throw new NegocioException(
                    "La capacidad del grupo (" + capacidadFinal
                            + ") supera la capacidad máxima de la pista (" + pista.getCapacidadMaxima() + ")",
                    HttpStatus.BAD_REQUEST
            );
        }

        List<GrupoAlumnoFijo> alumnosActivos = grupoAlumnoFijoRepository
                .findActivosPorGrupoYEntrenador(grupoId, entrenadorId);

        int maxPosicionOcupada = alumnosActivos.stream()
                .mapToInt(gaf -> gaf.getPosicionPista().intValue())
                .max()
                .orElse(0);
        int capacidadMinimaRequerida = Math.max(alumnosActivos.size(), maxPosicionOcupada);

        if (capacidadFinal < capacidadMinimaRequerida) {
            throw new NegocioException(
                    "No se puede reducir la capacidad a " + capacidadFinal
                            + " porque hay alumnos asignados hasta la posición " + capacidadMinimaRequerida
                            + ". Reubica o retira primero a esos alumnos.",
                    HttpStatus.CONFLICT
            );
        }

        validarSinSolapamientoHorario(
                entrenadorId,
                request.pistaId(),
                request.diaSemana(),
                request.horaInicio(),
                request.horaFin(),
                request.fechaInicioVigencia(),
                request.fechaFinVigencia(),
                grupoId
        );

        grupo.setPista(pista);
        grupo.setNombreGrupo(request.nombreGrupo().trim());
        grupo.setDiaSemana(request.diaSemana());
        grupo.setHoraInicio(request.horaInicio());
        grupo.setHoraFin(request.horaFin());
        grupo.setCapacidad(capacidadFinal);
        grupo.setModalidadCobro(request.modalidadCobro());
        grupo.setPrecioReferencia(request.precioReferencia());
        grupo.setFechaInicioVigencia(request.fechaInicioVigencia());
        grupo.setFechaFinVigencia(request.fechaFinVigencia());

        GrupoHorario grupoGuardado = grupoHorarioRepository.save(grupo);
        List<GrupoAlumnoFijoDto> alumnosDtos = grupoAlumnoFijoMapper.aListaDto(alumnosActivos);
        return grupoHorarioMapper.aDto(grupoGuardado, alumnosDtos);
    }

    @Override
    @Transactional
    public void eliminarGrupo(Long grupoId) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        GrupoHorario grupo = grupoHorarioRepository.findByIdAndEntrenadorIdAndDeletedAtIsNull(grupoId, entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Grupo horario no encontrado con id: " + grupoId));

        LocalDateTime ahora = LocalDateTime.now();
        List<GrupoAlumnoFijo> alumnosActivos = grupoAlumnoFijoRepository
                .findActivosPorGrupoYEntrenador(grupoId, entrenadorId);
        if (!alumnosActivos.isEmpty()) {
            alumnosActivos.forEach(asignacion -> asignacion.setDeletedAt(ahora));
            grupoAlumnoFijoRepository.saveAll(alumnosActivos);
        }

        grupo.setDeletedAt(ahora);
        grupoHorarioRepository.save(grupo);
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

    @Override
    @Transactional
    public GrupoAlumnoFijoDto actualizarAlumnoFijo(
            Long grupoId,
            Long asignacionId,
            ActualizarAlumnoFijoRequest request
    ) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        GrupoAlumnoFijo asignacion = grupoAlumnoFijoRepository
                .findActivoPorIdGrupoYEntrenador(asignacionId, grupoId, entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Asignación de alumno fijo no encontrada con id: " + asignacionId
                ));

        GrupoHorario grupo = asignacion.getGrupoHorario();
        if (request.posicionPista() > grupo.getCapacidad()) {
            throw new NegocioException(
                    "La posición de pista " + request.posicionPista()
                            + " excede la capacidad configurada del grupo (" + grupo.getCapacidad() + ")",
                    HttpStatus.BAD_REQUEST
            );
        }

        if (grupoAlumnoFijoRepository.existsByGrupoHorarioIdAndPosicionPistaAndIdNotAndDeletedAtIsNull(
                grupoId, request.posicionPista(), asignacionId
        )) {
            throw new NegocioException(
                    "La posición de pista " + request.posicionPista() + " ya está ocupada por otro alumno en este grupo",
                    HttpStatus.CONFLICT
            );
        }

        asignacion.setPosicionPista(request.posicionPista());
        asignacion.setPrecioPersonalizado(request.precioPersonalizado());

        GrupoAlumnoFijo guardada = grupoAlumnoFijoRepository.save(asignacion);
        return grupoAlumnoFijoMapper.aDto(guardada);
    }

    @Override
    @Transactional
    public void eliminarAlumnoFijo(Long grupoId, Long asignacionId) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        GrupoAlumnoFijo asignacion = grupoAlumnoFijoRepository
                .findActivoPorIdGrupoYEntrenador(asignacionId, grupoId, entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Asignación de alumno fijo no encontrada con id: " + asignacionId
                ));

        asignacion.setDeletedAt(LocalDateTime.now());
        grupoAlumnoFijoRepository.save(asignacion);
    }

    private void validarRangosTemporales(
            LocalTime horaInicio,
            LocalTime horaFin,
            LocalDate fechaInicioVigencia,
            LocalDate fechaFinVigencia
    ) {
        if (!horaFin.isAfter(horaInicio)) {
            throw new NegocioException(
                    "La hora de fin debe ser posterior a la hora de inicio",
                    HttpStatus.BAD_REQUEST
            );
        }
        if (fechaFinVigencia != null && fechaFinVigencia.isBefore(fechaInicioVigencia)) {
            throw new NegocioException(
                    "La fecha de fin de vigencia no puede ser anterior a la fecha de inicio",
                    HttpStatus.BAD_REQUEST
            );
        }
    }

    private void validarSinSolapamientoHorario(
            Long entrenadorId,
            Long pistaId,
            Integer diaSemana,
            LocalTime horaInicio,
            LocalTime horaFin,
            LocalDate fechaInicioVigencia,
            LocalDate fechaFinVigencia,
            Long grupoIdAExcluir
    ) {
        List<GrupoHorario> gruposMismoDia = grupoHorarioRepository
                .findByEntrenadorIdAndDiaSemanaAndDeletedAtIsNull(entrenadorId, diaSemana);

        for (GrupoHorario existente : gruposMismoDia) {
            if (grupoIdAExcluir != null && existente.getId().equals(grupoIdAExcluir)) {
                continue;
            }
            boolean solapanHoras = existente.getHoraInicio().isBefore(horaFin)
                    && horaInicio.isBefore(existente.getHoraFin());
            if (!solapanHoras) {
                continue;
            }
            if (!seSolapanVigencias(
                    existente.getFechaInicioVigencia(),
                    existente.getFechaFinVigencia(),
                    fechaInicioVigencia,
                    fechaFinVigencia
            )) {
                continue;
            }

            boolean mismaPista = existente.getPista().getId().equals(pistaId);
            String prefijo = mismaPista
                    ? "Ya existe un grupo en esa misma pista (" + existente.getPista().getNombre() + ")"
                    : "Ya tienes otro grupo programado en ese horario en " + existente.getPista().getNombre();

            throw new NegocioException(
                    prefijo + ": \"" + existente.getNombreGrupo() + "\" ("
                            + existente.getHoraInicio() + " - " + existente.getHoraFin() + ")",
                    HttpStatus.CONFLICT
            );
        }
    }

    private boolean seSolapanVigencias(
            LocalDate inicioA,
            LocalDate finA,
            LocalDate inicioB,
            LocalDate finB
    ) {
        LocalDate finEfectivoA = finA != null ? finA : LocalDate.MAX;
        LocalDate finEfectivoB = finB != null ? finB : LocalDate.MAX;
        return !inicioA.isAfter(finEfectivoB) && !inicioB.isAfter(finEfectivoA);
    }
}
