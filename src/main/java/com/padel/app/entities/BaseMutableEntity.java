package com.padel.app.entities;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@MappedSuperclass
public abstract class BaseMutableEntity extends BaseAuditableEntity {

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "activo_flag", insertable = false, updatable = false)
    private Byte activoFlag;
}
