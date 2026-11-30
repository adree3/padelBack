package com.padel.app.entities;

import com.padel.app.entities.enums.EstadoPagoCargo;
import com.padel.app.entities.enums.OrigenCargo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "cargos_alumno")
public class CargoAlumno extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entrenador_id", nullable = false)
    private Entrenador entrenador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alumno_id", nullable = false)
    private Alumno alumno;

    @Enumerated(EnumType.STRING)
    @Column(name = "origen_tipo", nullable = false, length = 30)
    private OrigenCargo origenTipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asistencia_sesion_id")
    private AsistenciaSesion asistenciaSesion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "suscripcion_bono_id")
    private SuscripcionBono suscripcionBono;

    @Column(name = "concepto", nullable = false, length = 255)
    private String concepto;

    @Column(name = "importe_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal importeTotal;

    @Column(name = "importe_pagado", nullable = false, precision = 10, scale = 2)
    private BigDecimal importePagado = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_pago", nullable = false, length = 30)
    private EstadoPagoCargo estadoPago = EstadoPagoCargo.PENDIENTE;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDate fechaEmision;

    @OneToMany(mappedBy = "cargoAlumno", fetch = FetchType.LAZY)
    private List<ConciliacionPago> conciliaciones = new ArrayList<>();
}
