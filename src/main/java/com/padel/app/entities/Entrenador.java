package com.padel.app.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "entrenadores")
public class Entrenador extends BaseAuditableEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @Column(name = "nombre_comercial", nullable = false, length = 150)
    private String nombreComercial;

    @Column(name = "iban_cobros", length = 34)
    private String ibanCobros;

    @Column(name = "horas_antelacion_cancelacion", nullable = false)
    private Integer horasAntelacionCancelacion = 24;

    @Column(name = "moneda", nullable = false, length = 3, columnDefinition = "CHAR(3)")
    private String moneda = "EUR";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "configuracion_json", columnDefinition = "JSON")
    private String configuracionJson;

    @OneToMany(mappedBy = "entrenador", fetch = FetchType.LAZY)
    private List<Club> clubes = new ArrayList<>();
}
