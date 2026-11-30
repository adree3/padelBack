package com.padel.app.entities;

import com.padel.app.entities.enums.EstadoAsistencia;
import com.padel.app.entities.enums.RolSesion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "asistencias_sesion")
public class AsistenciaSesion extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sesion_clase_id", nullable = false)
    private SesionClase sesionClase;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alumno_id", nullable = false)
    private Alumno alumno;

    @Column(name = "posicion_pista", nullable = false)
    private Byte posicionPista;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol_en_sesion", nullable = false, length = 30)
    private RolSesion rolEnSesion;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_asistencia", nullable = false, length = 30)
    private EstadoAsistencia estadoAsistencia = EstadoAsistencia.CONFIRMADO;

    @Column(name = "fecha_aviso_falta")
    private LocalDateTime fechaAvisoFalta;

    @Column(name = "importe_devengado", nullable = false, precision = 10, scale = 2)
    private BigDecimal importeDevengado = BigDecimal.ZERO;

    @Column(name = "genera_derecho_recuperacion", nullable = false)
    private Boolean generaDerechoRecuperacion = Boolean.FALSE;
}
