package com.padel.app.config;

import com.padel.app.exceptions.NegocioException;
import org.springframework.http.HttpStatus;

import java.util.Optional;

public final class TenantContext {

    private static final ThreadLocal<Long> TENANT_ACTUAL = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void setTenantId(Long entrenadorId) {
        TENANT_ACTUAL.set(entrenadorId);
    }

    public static Long getTenantId() {
        return TENANT_ACTUAL.get();
    }

    public static Optional<Long> getTenantIdOpcional() {
        return Optional.ofNullable(TENANT_ACTUAL.get());
    }

    public static Long getRequiredTenantId() {
        Long entrenadorId = TENANT_ACTUAL.get();
        if (entrenadorId == null) {
            throw new NegocioException(
                    "Tenant no proporcionado en el contexto de la petición",
                    HttpStatus.BAD_REQUEST
            );
        }
        return entrenadorId;
    }

    public static void clear() {
        TENANT_ACTUAL.remove();
    }
}
