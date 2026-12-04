package com.padel.app.services;

import com.padel.app.config.TenantContext;
import com.padel.app.dtos.ActualizarAlumnoRequest;
import com.padel.app.dtos.AlumnoDto;
import com.padel.app.dtos.CrearAlumnoRequest;
import com.padel.app.entities.Alumno;
import com.padel.app.entities.Entrenador;
import com.padel.app.exceptions.NegocioException;
import com.padel.app.mappers.AlumnoMapper;
import com.padel.app.repositories.AlumnoRepository;
import com.padel.app.repositories.EntrenadorRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AlumnoServiceImpl implements AlumnoService {

    private final AlumnoRepository alumnoRepository;
    private final EntrenadorRepository entrenadorRepository;
    private final AlumnoMapper alumnoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<AlumnoDto> listarAlumnos() {
        Long entrenadorId = TenantContext.getRequiredTenantId();
        List<Alumno> alumnos = alumnoRepository
                .findByEntrenadorIdAndDeletedAtIsNullOrderByApellidosAscNombreAsc(entrenadorId);
        return alumnoMapper.aListaDto(alumnos);
    }

    @Override
    @Transactional(readOnly = true)
    public AlumnoDto obtenerAlumnoPorUuid(String uuid) {
        Long entrenadorId = TenantContext.getRequiredTenantId();
        Alumno alumno = alumnoRepository
                .findConResponsableByUuidAndEntrenadorIdAndDeletedAtIsNull(uuid, entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Alumno no encontrado con uuid: " + uuid));
        return alumnoMapper.aDto(alumno);
    }

    @Override
    @Transactional
    public AlumnoDto crearAlumno(CrearAlumnoRequest request) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        Entrenador entrenador = entrenadorRepository.findByIdAndDeletedAtIsNull(entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Entrenador no encontrado con id: " + entrenadorId));

        String dniNormalizado = normalizarTextoOpcional(request.dni());
        if (dniNormalizado != null) {
            dniNormalizado = dniNormalizado.toUpperCase();
            if (alumnoRepository.existsByEntrenadorIdAndDniAndDeletedAtIsNull(entrenadorId, dniNormalizado)) {
                throw new NegocioException(
                        "Ya existe un alumno activo con el DNI: " + dniNormalizado,
                        HttpStatus.CONFLICT
                );
            }
        }

        Alumno responsablePago = resolverResponsablePago(request.responsablePagoId(), entrenadorId, null);

        Alumno alumno = alumnoMapper.aEntidad(request);
        alumno.setEntrenador(entrenador);
        alumno.setDni(dniNormalizado);
        String emailNormalizado = normalizarTextoOpcional(request.email());
        alumno.setEmail(emailNormalizado != null ? emailNormalizado.toLowerCase() : null);
        alumno.setResponsablePago(responsablePago);
        alumno.setSaldoActual(BigDecimal.ZERO);
        alumno.setClasesRecuperarDisponibles(0);

        Alumno alumnoGuardado = alumnoRepository.save(alumno);
        return alumnoMapper.aDto(alumnoGuardado);
    }

    @Override
    @Transactional
    public AlumnoDto actualizarAlumnoPorUuid(String uuid, ActualizarAlumnoRequest request) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        Alumno alumno = alumnoRepository
                .findConResponsableByUuidAndEntrenadorIdAndDeletedAtIsNull(uuid, entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Alumno no encontrado con uuid: " + uuid));

        String dniNormalizado = normalizarTextoOpcional(request.dni());
        if (dniNormalizado != null) {
            dniNormalizado = dniNormalizado.toUpperCase();
            if (alumnoRepository.existsByEntrenadorIdAndDniAndIdNotAndDeletedAtIsNull(
                    entrenadorId, dniNormalizado, alumno.getId())) {
                throw new NegocioException(
                        "Ya existe otro alumno activo con el DNI: " + dniNormalizado,
                        HttpStatus.CONFLICT
                );
            }
        }

        Alumno responsablePago = resolverResponsablePago(request.responsablePagoId(), entrenadorId, alumno.getId());

        alumno.setNombre(request.nombre().trim());
        alumno.setApellidos(request.apellidos().trim());
        alumno.setApodo(normalizarTextoOpcional(request.apodo()));
        alumno.setDni(dniNormalizado);
        alumno.setTelefono(normalizarTextoOpcional(request.telefono()));
        String emailNormalizado = normalizarTextoOpcional(request.email());
        alumno.setEmail(emailNormalizado != null ? emailNormalizado.toLowerCase() : null);
        alumno.setNivelJuego(normalizarTextoOpcional(request.nivelJuego()));
        alumno.setModalidadPagoDefecto(request.modalidadPagoDefecto());
        alumno.setPagadorHabitualNombre(normalizarTextoOpcional(request.pagadorHabitualNombre()));
        alumno.setResponsablePago(responsablePago);

        Alumno alumnoActualizado = alumnoRepository.save(alumno);
        return alumnoMapper.aDto(alumnoActualizado);
    }

    @Override
    @Transactional
    public void eliminarAlumnoPorUuid(String uuid) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        Alumno alumno = alumnoRepository
                .findConResponsableByUuidAndEntrenadorIdAndDeletedAtIsNull(uuid, entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Alumno no encontrado con uuid: " + uuid));

        alumno.setDeletedAt(LocalDateTime.now());
        alumnoRepository.save(alumno);
    }

    private Alumno resolverResponsablePago(Long responsablePagoId, Long entrenadorId, Long alumnoActualId) {
        if (responsablePagoId == null) {
            return null;
        }
        if (alumnoActualId != null && responsablePagoId.equals(alumnoActualId)) {
            throw new NegocioException(
                    "Un alumno no puede asignarse a sí mismo como responsable de pago",
                    HttpStatus.BAD_REQUEST
            );
        }
        return alumnoRepository
                .findByIdAndEntrenadorIdAndDeletedAtIsNull(responsablePagoId, entrenadorId)
                .orElseThrow(() -> new NegocioException(
                        "El responsable de pago con id " + responsablePagoId
                                + " no existe o no pertenece al entrenador actual",
                        HttpStatus.BAD_REQUEST
                ));
    }

    private String normalizarTextoOpcional(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
