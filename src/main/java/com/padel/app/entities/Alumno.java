package com.padel.app.entities;

import com.padel.app.entities.enums.ModalidadPago;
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
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "alumnos")
public class Alumno extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entrenador_id", nullable = false)
    private Entrenador entrenador;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "apellidos", nullable = false, length = 150)
    private String apellidos;

    @Column(name = "apodo", length = 80)
    private String apodo;

    @Column(name = "dni", length = 20)
    private String dni;

    @Column(name = "telefono", length = 25)
    private String telefono;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "nivel_juego", length = 50)
    private String nivelJuego;

    @Enumerated(EnumType.STRING)
    @Column(name = "modalidad_pago_defecto", length = 50)
    private ModalidadPago modalidadPagoDefecto;

    @Column(name = "saldo_actual", nullable = false, precision = 10, scale = 2)
    private BigDecimal saldoActual = BigDecimal.ZERO;

    @Column(name = "clases_recuperar_disponibles", nullable = false)
    private Integer clasesRecuperarDisponibles = 0;

    @Column(name = "pagador_habitual_nombre", length = 150)
    private String pagadorHabitualNombre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_pago_id")
    private Alumno responsablePago;

    @OneToMany(mappedBy = "responsablePago", fetch = FetchType.LAZY)
    private List<Alumno> alumnosACargo = new ArrayList<>();

    @OneToMany(mappedBy = "alumno", fetch = FetchType.LAZY)
    private List<SuscripcionBono> suscripcionesBonos = new ArrayList<>();
}
