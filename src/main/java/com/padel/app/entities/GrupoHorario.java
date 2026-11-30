package com.padel.app.entities;

import com.padel.app.entities.enums.ModalidadCobro;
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
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "grupos_horarios")
public class GrupoHorario extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entrenador_id", nullable = false)
    private Entrenador entrenador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pista_id", nullable = false)
    private Pista pista;

    @Column(name = "nombre_grupo", nullable = false, length = 150)
    private String nombreGrupo;

    @Column(name = "dia_semana", nullable = false)
    private Integer diaSemana;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @Column(name = "capacidad", nullable = false)
    private Integer capacidad = 4;

    @Enumerated(EnumType.STRING)
    @Column(name = "modalidad_cobro", nullable = false, length = 30)
    private ModalidadCobro modalidadCobro;

    @Column(name = "precio_referencia", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioReferencia;

    @Column(name = "fecha_inicio_vigencia", nullable = false)
    private LocalDate fechaInicioVigencia;

    @Column(name = "fecha_fin_vigencia")
    private LocalDate fechaFinVigencia;

    @OneToMany(mappedBy = "grupoHorario", fetch = FetchType.LAZY)
    private List<GrupoAlumnoFijo> alumnosFijos = new ArrayList<>();
}
