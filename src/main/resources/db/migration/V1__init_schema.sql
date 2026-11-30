-- ============================================================================
-- Migración inicial V1: Esquema de producción SaaS de gestión de escuelas de pádel
-- Motor: MySQL 8.0+ (InnoDB / utf8mb4_unicode_ci)
-- Convención de idioma: Español estricto (con excepción técnica de auditoría)
-- ============================================================================

-- 1. usuarios (mutable con borrado lógico)
CREATE TABLE usuarios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    uuid CHAR(36) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
    dni VARCHAR(20) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    apellidos VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    telefono VARCHAR(25) NULL,
    rol VARCHAR(30) NOT NULL,
    ultimo_login DATETIME(6) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    deleted_at DATETIME(6) NULL DEFAULT NULL,
    activo_flag TINYINT AS (IF(deleted_at IS NULL, 1, NULL)) VIRTUAL,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    version INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuarios_uuid UNIQUE (uuid),
    CONSTRAINT uk_usuarios_dni UNIQUE (dni),
    CONSTRAINT uk_usuarios_email UNIQUE (email),
    CONSTRAINT chk_usuarios_rol CHECK (rol IN ('SUPERADMIN', 'ENTRENADOR', 'ALUMNO'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. entrenadores (mutable con borrado lógico)
CREATE TABLE entrenadores (
    id BIGINT NOT NULL AUTO_INCREMENT,
    uuid CHAR(36) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
    usuario_id BIGINT NOT NULL,
    nombre_comercial VARCHAR(150) NOT NULL,
    iban_cobros VARCHAR(34) NULL,
    horas_antelacion_cancelacion INT NOT NULL DEFAULT 24,
    moneda CHAR(3) NOT NULL DEFAULT 'EUR',
    configuracion_json JSON NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    deleted_at DATETIME(6) NULL DEFAULT NULL,
    activo_flag TINYINT AS (IF(deleted_at IS NULL, 1, NULL)) VIRTUAL,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    version INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_entrenadores_uuid UNIQUE (uuid),
    CONSTRAINT uk_entrenadores_usuario_id UNIQUE (usuario_id),
    CONSTRAINT fk_entrenadores_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. clubes (mutable con borrado lógico)
CREATE TABLE clubes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    uuid CHAR(36) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
    entrenador_id BIGINT NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    direccion VARCHAR(255) NULL,
    notas TEXT NULL,
    color_hex CHAR(7) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    deleted_at DATETIME(6) NULL DEFAULT NULL,
    activo_flag TINYINT AS (IF(deleted_at IS NULL, 1, NULL)) VIRTUAL,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    version INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_clubes_uuid UNIQUE (uuid),
    CONSTRAINT fk_clubes_entrenador FOREIGN KEY (entrenador_id) REFERENCES entrenadores (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. pistas (mutable con borrado lógico)
CREATE TABLE pistas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    uuid CHAR(36) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
    club_id BIGINT NOT NULL,
    entrenador_id BIGINT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    es_cubierta BOOLEAN NOT NULL DEFAULT FALSE,
    superficie VARCHAR(30) NOT NULL,
    tipo_pared VARCHAR(30) NOT NULL,
    capacidad_maxima INT NOT NULL DEFAULT 4,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    deleted_at DATETIME(6) NULL DEFAULT NULL,
    activo_flag TINYINT AS (IF(deleted_at IS NULL, 1, NULL)) VIRTUAL,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    version INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_pistas_uuid UNIQUE (uuid),
    CONSTRAINT chk_pistas_superficie CHECK (superficie IN ('MOQUETA_AZUL', 'MOQUETA_VERDE', 'HORMIGON')),
    CONSTRAINT chk_pistas_tipo_pared CHECK (tipo_pared IN ('CRISTAL', 'MURO')),
    CONSTRAINT fk_pistas_club FOREIGN KEY (club_id) REFERENCES clubes (id),
    CONSTRAINT fk_pistas_entrenador FOREIGN KEY (entrenador_id) REFERENCES entrenadores (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. bloqueos_calendario (mutable con borrado lógico)
CREATE TABLE bloqueos_calendario (
    id BIGINT NOT NULL AUTO_INCREMENT,
    uuid CHAR(36) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
    entrenador_id BIGINT NOT NULL,
    club_id BIGINT NULL,
    pista_id BIGINT NULL,
    fecha_inicio DATETIME(6) NOT NULL,
    fecha_fin DATETIME(6) NOT NULL,
    tipo_bloqueo VARCHAR(30) NOT NULL,
    motivo VARCHAR(255) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    deleted_at DATETIME(6) NULL DEFAULT NULL,
    activo_flag TINYINT AS (IF(deleted_at IS NULL, 1, NULL)) VIRTUAL,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    version INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    INDEX idx_bloqueos_rango (entrenador_id, deleted_at, fecha_inicio, fecha_fin),
    CONSTRAINT uk_bloqueos_calendario_uuid UNIQUE (uuid),
    CONSTRAINT chk_bloqueos_calendario_fechas CHECK (fecha_fin > fecha_inicio),
    CONSTRAINT chk_bloqueos_calendario_tipo CHECK (tipo_bloqueo IN ('VACACIONES', 'FESTIVO', 'CIERRE_CLUB', 'MANTENIMIENTO', 'TORNEO')),
    CONSTRAINT fk_bloqueos_calendario_entrenador FOREIGN KEY (entrenador_id) REFERENCES entrenadores (id),
    CONSTRAINT fk_bloqueos_calendario_club FOREIGN KEY (club_id) REFERENCES clubes (id),
    CONSTRAINT fk_bloqueos_calendario_pista FOREIGN KEY (pista_id) REFERENCES pistas (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. servicios (mutable con borrado lógico)
CREATE TABLE servicios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    uuid CHAR(36) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
    entrenador_id BIGINT NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT NULL,
    tipo_facturacion VARCHAR(30) NOT NULL,
    precio DECIMAL(10, 2) NOT NULL,
    numero_clases_incluidas INT NULL,
    dias_caducidad INT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    deleted_at DATETIME(6) NULL DEFAULT NULL,
    activo_flag TINYINT AS (IF(deleted_at IS NULL, 1, NULL)) VIRTUAL,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    version INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_servicios_uuid UNIQUE (uuid),
    CONSTRAINT chk_servicios_tipo_facturacion CHECK (tipo_facturacion IN ('CLASE_SUELTA', 'CUOTA_MENSUAL', 'BONO_CLASES', 'PRECIO_PISTA')),
    CONSTRAINT chk_servicios_precio CHECK (precio >= 0),
    CONSTRAINT fk_servicios_entrenador FOREIGN KEY (entrenador_id) REFERENCES entrenadores (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. alumnos (mutable con borrado lógico)
CREATE TABLE alumnos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    uuid CHAR(36) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
    entrenador_id BIGINT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    apellidos VARCHAR(150) NOT NULL,
    apodo VARCHAR(80) NULL,
    dni VARCHAR(20) NULL,
    telefono VARCHAR(25) NULL,
    email VARCHAR(150) NULL,
    nivel_juego VARCHAR(50) NULL,
    modalidad_pago_defecto VARCHAR(50) NULL,
    saldo_actual DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    clases_recuperar_disponibles INT NOT NULL DEFAULT 0,
    pagador_habitual_nombre VARCHAR(150) NULL,
    responsable_pago_id BIGINT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    deleted_at DATETIME(6) NULL DEFAULT NULL,
    activo_flag TINYINT AS (IF(deleted_at IS NULL, 1, NULL)) VIRTUAL,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    version INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    INDEX idx_alumnos_tenant (entrenador_id, deleted_at, apellidos, nombre),
    CONSTRAINT uk_alumnos_uuid UNIQUE (uuid),
    CONSTRAINT uk_alumnos_entrenador_dni UNIQUE (entrenador_id, dni, activo_flag),
    CONSTRAINT fk_alumnos_entrenador FOREIGN KEY (entrenador_id) REFERENCES entrenadores (id),
    CONSTRAINT fk_alumnos_responsable_pago FOREIGN KEY (responsable_pago_id) REFERENCES alumnos (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. suscripciones_bonos_alumno (mutable con borrado lógico)
CREATE TABLE suscripciones_bonos_alumno (
    id BIGINT NOT NULL AUTO_INCREMENT,
    uuid CHAR(36) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
    entrenador_id BIGINT NOT NULL,
    alumno_id BIGINT NOT NULL,
    servicio_id BIGINT NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    precio_acordado DECIMAL(10, 2) NOT NULL,
    clases_totales_bono INT NULL,
    clases_restantes_bono INT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin_caducidad DATE NULL,
    estado VARCHAR(30) NOT NULL DEFAULT 'ACTIVO',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    deleted_at DATETIME(6) NULL DEFAULT NULL,
    activo_flag TINYINT AS (IF(deleted_at IS NULL, 1, NULL)) VIRTUAL,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    version INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_suscripciones_bonos_alumno_uuid UNIQUE (uuid),
    CONSTRAINT chk_suscripciones_bonos_tipo CHECK (tipo IN ('MENSUALIDAD', 'BONO')),
    CONSTRAINT chk_suscripciones_bonos_estado CHECK (estado IN ('ACTIVO', 'AGOTADO', 'PAUSADO', 'CANCELADO')),
    CONSTRAINT fk_suscripciones_bonos_entrenador FOREIGN KEY (entrenador_id) REFERENCES entrenadores (id),
    CONSTRAINT fk_suscripciones_bonos_alumno FOREIGN KEY (alumno_id) REFERENCES alumnos (id),
    CONSTRAINT fk_suscripciones_bonos_servicio FOREIGN KEY (servicio_id) REFERENCES servicios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. grupos_horarios (mutable con borrado lógico)
CREATE TABLE grupos_horarios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    uuid CHAR(36) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
    entrenador_id BIGINT NOT NULL,
    pista_id BIGINT NOT NULL,
    nombre_grupo VARCHAR(150) NOT NULL,
    dia_semana INT NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    capacidad INT NOT NULL DEFAULT 4,
    modalidad_cobro VARCHAR(30) NOT NULL,
    precio_referencia DECIMAL(10, 2) NOT NULL,
    fecha_inicio_vigencia DATE NOT NULL,
    fecha_fin_vigencia DATE NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    deleted_at DATETIME(6) NULL DEFAULT NULL,
    activo_flag TINYINT AS (IF(deleted_at IS NULL, 1, NULL)) VIRTUAL,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    version INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_grupos_horarios_uuid UNIQUE (uuid),
    CONSTRAINT chk_grupos_horarios_dia_semana CHECK (dia_semana BETWEEN 1 AND 7),
    CONSTRAINT chk_grupos_horarios_horas CHECK (hora_fin > hora_inicio),
    CONSTRAINT chk_grupos_horarios_modalidad CHECK (modalidad_cobro IN ('POR_ALUMNO', 'PISTA_DIVIDIDA')),
    CONSTRAINT fk_grupos_horarios_entrenador FOREIGN KEY (entrenador_id) REFERENCES entrenadores (id),
    CONSTRAINT fk_grupos_horarios_pista FOREIGN KEY (pista_id) REFERENCES pistas (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. grupos_alumnos_fijos (mutable con borrado lógico)
CREATE TABLE grupos_alumnos_fijos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    uuid CHAR(36) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
    grupo_horario_id BIGINT NOT NULL,
    alumno_id BIGINT NOT NULL,
    posicion_pista TINYINT NOT NULL,
    precio_personalizado DECIMAL(10, 2) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    deleted_at DATETIME(6) NULL DEFAULT NULL,
    activo_flag TINYINT AS (IF(deleted_at IS NULL, 1, NULL)) VIRTUAL,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    version INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_grupos_alumnos_fijos_uuid UNIQUE (uuid),
    CONSTRAINT uk_grupos_alumnos_fijos_alumno UNIQUE (grupo_horario_id, alumno_id, activo_flag),
    CONSTRAINT uk_grupos_alumnos_fijos_posicion UNIQUE (grupo_horario_id, posicion_pista, activo_flag),
    CONSTRAINT chk_grupos_alumnos_fijos_posicion CHECK (posicion_pista BETWEEN 1 AND 6),
    CONSTRAINT fk_grupos_alumnos_fijos_grupo FOREIGN KEY (grupo_horario_id) REFERENCES grupos_horarios (id),
    CONSTRAINT fk_grupos_alumnos_fijos_alumno FOREIGN KEY (alumno_id) REFERENCES alumnos (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 11. sesiones_clase (mutable con borrado lógico)
CREATE TABLE sesiones_clase (
    id BIGINT NOT NULL AUTO_INCREMENT,
    uuid CHAR(36) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
    entrenador_id BIGINT NOT NULL,
    grupo_horario_id BIGINT NULL,
    pista_id BIGINT NOT NULL,
    fecha DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    estado VARCHAR(30) NOT NULL DEFAULT 'PROGRAMADA',
    notas TEXT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    deleted_at DATETIME(6) NULL DEFAULT NULL,
    activo_flag TINYINT AS (IF(deleted_at IS NULL, 1, NULL)) VIRTUAL,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    version INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    INDEX idx_sesiones_clase_agenda (entrenador_id, deleted_at, fecha, hora_inicio),
    CONSTRAINT uk_sesiones_clase_uuid UNIQUE (uuid),
    CONSTRAINT chk_sesiones_clase_horas CHECK (hora_fin > hora_inicio),
    CONSTRAINT chk_sesiones_clase_estado CHECK (estado IN ('PROGRAMADA', 'IMPARTIDA', 'CANCELADA_LLUVIA', 'CANCELADA_PROFE', 'FESTIVO')),
    CONSTRAINT fk_sesiones_clase_entrenador FOREIGN KEY (entrenador_id) REFERENCES entrenadores (id),
    CONSTRAINT fk_sesiones_clase_grupo FOREIGN KEY (grupo_horario_id) REFERENCES grupos_horarios (id),
    CONSTRAINT fk_sesiones_clase_pista FOREIGN KEY (pista_id) REFERENCES pistas (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 12. asistencias_sesion (mutable con borrado lógico)
CREATE TABLE asistencias_sesion (
    id BIGINT NOT NULL AUTO_INCREMENT,
    uuid CHAR(36) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
    sesion_clase_id BIGINT NOT NULL,
    alumno_id BIGINT NOT NULL,
    posicion_pista TINYINT NOT NULL,
    rol_en_sesion VARCHAR(30) NOT NULL,
    estado_asistencia VARCHAR(30) NOT NULL DEFAULT 'CONFIRMADO',
    fecha_aviso_falta DATETIME(6) NULL DEFAULT NULL,
    importe_devengado DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    genera_derecho_recuperacion BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    deleted_at DATETIME(6) NULL DEFAULT NULL,
    activo_flag TINYINT AS (IF(deleted_at IS NULL, 1, NULL)) VIRTUAL,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    version INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_asistencias_sesion_uuid UNIQUE (uuid),
    CONSTRAINT uk_asistencias_sesion_alumno UNIQUE (sesion_clase_id, alumno_id, activo_flag),
    CONSTRAINT uk_asistencias_sesion_posicion UNIQUE (sesion_clase_id, posicion_pista, activo_flag),
    CONSTRAINT chk_asistencias_sesion_posicion CHECK (posicion_pista BETWEEN 1 AND 6),
    CONSTRAINT chk_asistencias_sesion_rol CHECK (rol_en_sesion IN ('TITULAR', 'RECUPERACION', 'INVITADO')),
    CONSTRAINT chk_asistencias_sesion_estado CHECK (estado_asistencia IN ('CONFIRMADO', 'ASISTIO', 'FALTA_CON_AVISO', 'FALTA_SIN_AVISO')),
    CONSTRAINT fk_asistencias_sesion_clase FOREIGN KEY (sesion_clase_id) REFERENCES sesiones_clase (id),
    CONSTRAINT fk_asistencias_sesion_alumno FOREIGN KEY (alumno_id) REFERENCES alumnos (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 13. bolsa_recuperaciones (mutable con borrado lógico)
CREATE TABLE bolsa_recuperaciones (
    id BIGINT NOT NULL AUTO_INCREMENT,
    uuid CHAR(36) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
    entrenador_id BIGINT NOT NULL,
    alumno_id BIGINT NOT NULL,
    asistencia_origen_id BIGINT NOT NULL,
    asistencia_consumo_id BIGINT NULL,
    estado VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE',
    fecha_caducidad DATE NULL,
    motivo_manual VARCHAR(255) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    deleted_at DATETIME(6) NULL DEFAULT NULL,
    activo_flag TINYINT AS (IF(deleted_at IS NULL, 1, NULL)) VIRTUAL,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    version INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_bolsa_recuperaciones_uuid UNIQUE (uuid),
    CONSTRAINT chk_bolsa_recuperaciones_estado CHECK (estado IN ('PENDIENTE', 'CONSUMIDA', 'CADUCADA', 'ANULADA')),
    CONSTRAINT fk_bolsa_recuperaciones_entrenador FOREIGN KEY (entrenador_id) REFERENCES entrenadores (id),
    CONSTRAINT fk_bolsa_recuperaciones_alumno FOREIGN KEY (alumno_id) REFERENCES alumnos (id),
    CONSTRAINT fk_bolsa_recuperaciones_asistencia_origen FOREIGN KEY (asistencia_origen_id) REFERENCES asistencias_sesion (id),
    CONSTRAINT fk_bolsa_recuperaciones_asistencia_consumo FOREIGN KEY (asistencia_consumo_id) REFERENCES asistencias_sesion (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 14. cargos_alumno (mutable con borrado lógico)
CREATE TABLE cargos_alumno (
    id BIGINT NOT NULL AUTO_INCREMENT,
    uuid CHAR(36) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
    entrenador_id BIGINT NOT NULL,
    alumno_id BIGINT NOT NULL,
    origen_tipo VARCHAR(30) NOT NULL,
    asistencia_sesion_id BIGINT NULL,
    suscripcion_bono_id BIGINT NULL,
    concepto VARCHAR(255) NOT NULL,
    importe_total DECIMAL(10, 2) NOT NULL,
    importe_pagado DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    estado_pago VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE',
    fecha_emision DATE NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    deleted_at DATETIME(6) NULL DEFAULT NULL,
    activo_flag TINYINT AS (IF(deleted_at IS NULL, 1, NULL)) VIRTUAL,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    version INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_cargos_alumno_uuid UNIQUE (uuid),
    CONSTRAINT chk_cargos_alumno_origen CHECK (origen_tipo IN ('CLASE_SUELTA', 'CUOTA_MENSUAL', 'BONO', 'AJUSTE')),
    CONSTRAINT chk_cargos_alumno_estado CHECK (estado_pago IN ('PENDIENTE', 'PARCIAL', 'PAGADO', 'ANULADO')),
    CONSTRAINT chk_cargos_alumno_importes CHECK (importe_total >= 0 AND importe_pagado >= 0),
    CONSTRAINT fk_cargos_alumno_entrenador FOREIGN KEY (entrenador_id) REFERENCES entrenadores (id),
    CONSTRAINT fk_cargos_alumno_alumno FOREIGN KEY (alumno_id) REFERENCES alumnos (id),
    CONSTRAINT fk_cargos_alumno_asistencia FOREIGN KEY (asistencia_sesion_id) REFERENCES asistencias_sesion (id),
    CONSTRAINT fk_cargos_alumno_suscripcion_bono FOREIGN KEY (suscripcion_bono_id) REFERENCES suscripciones_bonos_alumno (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 15. pagos (mutable sin borrado lógico: auditable con control optimista de concurrencia)
CREATE TABLE pagos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    uuid CHAR(36) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
    entrenador_id BIGINT NOT NULL,
    alumno_id BIGINT NULL,
    metodo_pago VARCHAR(30) NOT NULL,
    importe DECIMAL(10, 2) NOT NULL,
    fecha_pago DATETIME(6) NOT NULL,
    estado VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE',
    nombre_ordenante_banco VARCHAR(150) NULL,
    referencia_externa_banco VARCHAR(120) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    version INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_pagos_uuid UNIQUE (uuid),
    CONSTRAINT uk_pagos_referencia_externa_banco UNIQUE (referencia_externa_banco),
    CONSTRAINT chk_pagos_metodo CHECK (metodo_pago IN ('TRANSFERENCIA', 'BIZUM', 'EFECTIVO')),
    CONSTRAINT chk_pagos_estado CHECK (estado IN ('CONFIRMADO', 'PENDIENTE', 'RECHAZADO')),
    CONSTRAINT chk_pagos_importe CHECK (importe >= 0),
    CONSTRAINT fk_pagos_entrenador FOREIGN KEY (entrenador_id) REFERENCES entrenadores (id),
    CONSTRAINT fk_pagos_alumno FOREIGN KEY (alumno_id) REFERENCES alumnos (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLAS INMUTABLES (sin updated_at, deleted_at, updated_by ni version)
-- ============================================================================

-- 16. conciliaciones_pago (inmutable)
CREATE TABLE conciliaciones_pago (
    id BIGINT NOT NULL AUTO_INCREMENT,
    pago_id BIGINT NOT NULL,
    cargo_alumno_id BIGINT NOT NULL,
    importe_aplicado DECIMAL(10, 2) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT chk_conciliaciones_pago_importe CHECK (importe_aplicado > 0),
    CONSTRAINT fk_conciliaciones_pago_pago FOREIGN KEY (pago_id) REFERENCES pagos (id),
    CONSTRAINT fk_conciliaciones_pago_cargo FOREIGN KEY (cargo_alumno_id) REFERENCES cargos_alumno (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 17. logs_auditoria (inmutable; entrenador_id nullable para acciones globales de SUPERADMIN)
CREATE TABLE logs_auditoria (
    id BIGINT NOT NULL AUTO_INCREMENT,
    entrenador_id BIGINT NULL,
    usuario_actor_id BIGINT NOT NULL,
    accion VARCHAR(80) NOT NULL,
    entidad_afectada VARCHAR(100) NOT NULL,
    entidad_id BIGINT NOT NULL,
    datos_anteriores JSON NULL,
    datos_nuevos JSON NULL,
    ip_origen VARCHAR(45) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_logs_auditoria_entrenador FOREIGN KEY (entrenador_id) REFERENCES entrenadores (id),
    CONSTRAINT fk_logs_auditoria_usuario_actor FOREIGN KEY (usuario_actor_id) REFERENCES usuarios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
