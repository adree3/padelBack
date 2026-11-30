package com.padel.app.entities;

import com.padel.app.entities.enums.SuperficiePista;
import com.padel.app.entities.enums.TipoPared;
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

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "pistas")
public class Pista extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "club_id", nullable = false)
    private Club club;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entrenador_id", nullable = false)
    private Entrenador entrenador;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "es_cubierta", nullable = false)
    private Boolean esCubierta = Boolean.FALSE;

    @Enumerated(EnumType.STRING)
    @Column(name = "superficie", nullable = false, length = 30)
    private SuperficiePista superficie;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_pared", nullable = false, length = 30)
    private TipoPared tipoPared;

    @Column(name = "capacidad_maxima", nullable = false)
    private Integer capacidadMaxima = 4;
}
