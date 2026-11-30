package com.padel.app.services;

import com.padel.app.config.TenantContext;
import com.padel.app.dtos.CargoAlumnoDto;
import com.padel.app.dtos.ConciliacionPagoDto;
import com.padel.app.dtos.ConciliarPagoRequest;
import com.padel.app.dtos.CrearCargoManualRequest;
import com.padel.app.dtos.PagoDto;
import com.padel.app.dtos.RegistrarPagoRequest;
import com.padel.app.entities.Alumno;
import com.padel.app.entities.CargoAlumno;
import com.padel.app.entities.ConciliacionPago;
import com.padel.app.entities.Entrenador;
import com.padel.app.entities.Pago;
import com.padel.app.entities.enums.EstadoPago;
import com.padel.app.entities.enums.EstadoPagoCargo;
import com.padel.app.exceptions.NegocioException;
import com.padel.app.mappers.CargoAlumnoMapper;
import com.padel.app.mappers.ConciliacionPagoMapper;
import com.padel.app.mappers.PagoMapper;
import com.padel.app.repositories.AlumnoRepository;
import com.padel.app.repositories.CargoAlumnoRepository;
import com.padel.app.repositories.ConciliacionPagoRepository;
import com.padel.app.repositories.EntrenadorRepository;
import com.padel.app.repositories.PagoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FinanzasServiceImpl implements FinanzasService {

    private static final int MAX_LONGITUD_CONCEPTO = 255;
    private static final List<EstadoPagoCargo> ESTADOS_CARGO_PENDIENTES = List.of(
            EstadoPagoCargo.PENDIENTE,
            EstadoPagoCargo.PARCIAL
    );

    private final CargoAlumnoRepository cargoAlumnoRepository;
    private final PagoRepository pagoRepository;
    private final ConciliacionPagoRepository conciliacionPagoRepository;
    private final AlumnoRepository alumnoRepository;
    private final EntrenadorRepository entrenadorRepository;
    private final CargoAlumnoMapper cargoAlumnoMapper;
    private final PagoMapper pagoMapper;
    private final ConciliacionPagoMapper conciliacionPagoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CargoAlumnoDto> listarCargosPendientes(Long alumnoId) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        alumnoRepository.findByIdAndEntrenadorIdAndDeletedAtIsNull(alumnoId, entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Alumno no encontrado con id: " + alumnoId));

        List<CargoAlumno> cargos = cargoAlumnoRepository
                .findByAlumnoIdAndEntrenadorIdAndEstadoPagoInAndDeletedAtIsNullOrderByFechaEmisionAsc(
                        alumnoId,
                        entrenadorId,
                        ESTADOS_CARGO_PENDIENTES
                );
        return cargoAlumnoMapper.aListaDto(cargos);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoDto> listarPagosPendientes() {
        Long entrenadorId = TenantContext.getRequiredTenantId();
        List<Pago> pagos = pagoRepository.findByEntrenadorIdAndEstadoOrderByFechaPagoDesc(
                entrenadorId,
                EstadoPago.PENDIENTE
        );
        return pagoMapper.aListaDto(pagos);
    }

    @Override
    @Transactional
    public CargoAlumnoDto crearCargoManual(CrearCargoManualRequest request) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        Entrenador entrenador = entrenadorRepository.findByIdAndDeletedAtIsNull(entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Entrenador no encontrado con id: " + entrenadorId));

        Alumno alumnoSolicitado = alumnoRepository
                .findConResponsableByIdAndEntrenadorIdAndDeletedAtIsNull(request.alumnoId(), entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Alumno no encontrado con id: " + request.alumnoId()));

        Alumno titularCargo = alumnoSolicitado;
        String conceptoFinal = request.concepto().trim();

        Alumno responsablePago = alumnoSolicitado.getResponsablePago();
        if (responsablePago != null && responsablePago.getDeletedAt() == null) {
            if (!responsablePago.getEntrenador().getId().equals(entrenadorId)) {
                throw new NegocioException(
                        "El responsable de pago asociado no pertenece al entrenador actual",
                        HttpStatus.CONFLICT
                );
            }
            titularCargo = responsablePago;
            String nombreHijo = (alumnoSolicitado.getNombre() + " " + alumnoSolicitado.getApellidos()).trim();
            conceptoFinal = construirConceptoConAlumno(conceptoFinal, nombreHijo);
        }

        CargoAlumno cargo = new CargoAlumno();
        cargo.setEntrenador(entrenador);
        cargo.setAlumno(titularCargo);
        cargo.setOrigenTipo(request.origenTipo());
        cargo.setConcepto(conceptoFinal);
        cargo.setImporteTotal(request.importeTotal());
        cargo.setImportePagado(BigDecimal.ZERO);
        cargo.setEstadoPago(EstadoPagoCargo.PENDIENTE);
        cargo.setFechaEmision(LocalDate.now());

        BigDecimal saldoPrevio = titularCargo.getSaldoActual() != null
                ? titularCargo.getSaldoActual()
                : BigDecimal.ZERO;
        titularCargo.setSaldoActual(saldoPrevio.subtract(request.importeTotal()));

        CargoAlumno cargoGuardado = cargoAlumnoRepository.save(cargo);
        return cargoAlumnoMapper.aDto(cargoGuardado);
    }

    @Override
    @Transactional
    public PagoDto registrarPago(RegistrarPagoRequest request) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        Entrenador entrenador = entrenadorRepository.findByIdAndDeletedAtIsNull(entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Entrenador no encontrado con id: " + entrenadorId));

        Alumno alumno = null;
        if (request.alumnoId() != null) {
            alumno = alumnoRepository.findByIdAndEntrenadorIdAndDeletedAtIsNull(request.alumnoId(), entrenadorId)
                    .orElseThrow(() -> new EntityNotFoundException("Alumno no encontrado con id: " + request.alumnoId()));
        }

        String referenciaNormalizada = normalizarTextoOpcional(request.referenciaExternaBanco());
        if (referenciaNormalizada != null && pagoRepository.existsByReferenciaExternaBanco(referenciaNormalizada)) {
            throw new NegocioException(
                    "Ya existe un pago registrado con la referencia externa bancaria: " + referenciaNormalizada,
                    HttpStatus.CONFLICT
            );
        }

        Pago pago = new Pago();
        pago.setEntrenador(entrenador);
        pago.setAlumno(alumno);
        pago.setMetodoPago(request.metodoPago());
        pago.setImporte(request.importe());
        pago.setFechaPago(request.fechaPago());
        pago.setEstado(EstadoPago.PENDIENTE);
        pago.setNombreOrdenanteBanco(normalizarTextoOpcional(request.nombreOrdenanteBanco()));
        pago.setReferenciaExternaBanco(referenciaNormalizada);

        Pago pagoGuardado = pagoRepository.save(pago);
        return pagoMapper.aDto(pagoGuardado);
    }

    @Override
    @Transactional
    public ConciliacionPagoDto conciliarPago(ConciliarPagoRequest request) {
        Long entrenadorId = TenantContext.getRequiredTenantId();

        Pago pago = pagoRepository.findParaConciliarByIdAndEntrenadorId(request.pagoId(), entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException("Pago no encontrado con id: " + request.pagoId()));

        CargoAlumno cargo = cargoAlumnoRepository
                .findByIdAndEntrenadorIdAndDeletedAtIsNull(request.cargoAlumnoId(), entrenadorId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Cargo de alumno no encontrado con id: " + request.cargoAlumnoId()
                ));

        if (pago.getEstado() == EstadoPago.RECHAZADO) {
            throw new NegocioException("No se puede conciliar un pago en estado RECHAZADO", HttpStatus.CONFLICT);
        }
        if (pago.getEstado() == EstadoPago.CONFIRMADO) {
            throw new NegocioException("El pago ya está completamente conciliado (CONFIRMADO)", HttpStatus.CONFLICT);
        }
        if (cargo.getEstadoPago() == EstadoPagoCargo.ANULADO || cargo.getEstadoPago() == EstadoPagoCargo.PAGADO) {
            throw new NegocioException(
                    "El cargo no admite conciliaciones en estado " + cargo.getEstadoPago(),
                    HttpStatus.CONFLICT
            );
        }

        Alumno titularCargo = cargo.getAlumno();
        if (pago.getAlumno() != null && !pago.getAlumno().getId().equals(titularCargo.getId())) {
            throw new NegocioException(
                    "El pago pertenece a un alumno distinto al titular del cargo",
                    HttpStatus.BAD_REQUEST
            );
        }

        BigDecimal totalAplicadoPrevio = conciliacionPagoRepository.sumarImporteAplicadoPorPago(pago.getId());
        BigDecimal disponiblePago = pago.getImporte().subtract(totalAplicadoPrevio);
        if (request.importeAplicado().compareTo(disponiblePago) > 0) {
            throw new NegocioException(
                    "El importe aplicado (" + request.importeAplicado()
                            + ") supera el importe disponible del pago (" + disponiblePago + ")",
                    HttpStatus.BAD_REQUEST
            );
        }

        BigDecimal importePagadoPrevio = cargo.getImportePagado() != null
                ? cargo.getImportePagado()
                : BigDecimal.ZERO;
        BigDecimal deudaPendiente = cargo.getImporteTotal().subtract(importePagadoPrevio);
        if (request.importeAplicado().compareTo(deudaPendiente) > 0) {
            throw new NegocioException(
                    "El importe aplicado (" + request.importeAplicado()
                            + ") supera la deuda pendiente del cargo (" + deudaPendiente + ")",
                    HttpStatus.BAD_REQUEST
            );
        }

        ConciliacionPago conciliacion = new ConciliacionPago();
        conciliacion.setPago(pago);
        conciliacion.setCargoAlumno(cargo);
        conciliacion.setImporteAplicado(request.importeAplicado());
        ConciliacionPago conciliacionGuardada = conciliacionPagoRepository.save(conciliacion);

        BigDecimal nuevoImportePagado = importePagadoPrevio.add(request.importeAplicado());
        cargo.setImportePagado(nuevoImportePagado);
        cargo.setEstadoPago(
                nuevoImportePagado.compareTo(cargo.getImporteTotal()) >= 0
                        ? EstadoPagoCargo.PAGADO
                        : EstadoPagoCargo.PARCIAL
        );
        cargoAlumnoRepository.save(cargo);

        BigDecimal saldoPrevio = titularCargo.getSaldoActual() != null
                ? titularCargo.getSaldoActual()
                : BigDecimal.ZERO;
        titularCargo.setSaldoActual(saldoPrevio.add(request.importeAplicado()));

        if (pago.getAlumno() == null) {
            pago.setAlumno(titularCargo);
        }
        BigDecimal nuevoDisponiblePago = disponiblePago.subtract(request.importeAplicado());
        if (nuevoDisponiblePago.compareTo(BigDecimal.ZERO) == 0) {
            pago.setEstado(EstadoPago.CONFIRMADO);
        }
        pagoRepository.save(pago);

        return conciliacionPagoMapper.aDto(conciliacionGuardada);
    }

    private String construirConceptoConAlumno(String conceptoBase, String nombreAlumno) {
        String sufijo = " (Alumno: " + nombreAlumno + ")";
        String combinado = conceptoBase + sufijo;
        if (combinado.length() <= MAX_LONGITUD_CONCEPTO) {
            return combinado;
        }
        return combinado.substring(0, MAX_LONGITUD_CONCEPTO);
    }

    private String normalizarTextoOpcional(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
