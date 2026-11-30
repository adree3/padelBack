package com.padel.app.exceptions;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NegocioException.class)
    public ProblemDetail manejarNegocioException(NegocioException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(ex.getStatus(), ex.getMessage());
        problem.setTitle("Error de regla de negocio");
        problem.setType(URI.create("urn:padel:error:negocio"));
        enriquecerMetadatos(problem, request);
        return problem;
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail manejarEntityNotFoundException(EntityNotFoundException ex, HttpServletRequest request) {
        String detalle = (ex.getMessage() != null && !ex.getMessage().isBlank())
                ? ex.getMessage()
                : "El recurso solicitado no existe";
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, detalle);
        problem.setTitle("Recurso no encontrado");
        problem.setType(URI.create("urn:padel:error:no-encontrado"));
        enriquecerMetadatos(problem, request);
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail manejarValidacionException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> erroresCampos = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            erroresCampos.merge(
                    fieldError.getField(),
                    fieldError.getDefaultMessage() != null ? fieldError.getDefaultMessage() : "Valor inválido",
                    (previo, nuevo) -> previo + "; " + nuevo
            );
        }

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Uno o más campos de la petición contienen errores de validación"
        );
        problem.setTitle("Error de validación");
        problem.setType(URI.create("urn:padel:error:validacion"));
        problem.setProperty("errores", erroresCampos);
        enriquecerMetadatos(problem, request);
        return problem;
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail manejarConcurrenciaException(
            ObjectOptimisticLockingFailureException ex,
            HttpServletRequest request
    ) {
        log.warn("Conflicto de bloqueo optimista en {}: {}", request.getRequestURI(), ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "El registro fue modificado concurrentemente por otro proceso. Recarga los datos e inténtalo de nuevo."
        );
        problem.setTitle("Conflicto de concurrencia");
        problem.setType(URI.create("urn:padel:error:concurrencia"));
        enriquecerMetadatos(problem, request);
        return problem;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail manejarIntegridadDatosException(
            DataIntegrityViolationException ex,
            HttpServletRequest request
    ) {
        log.warn("Violación de integridad de datos en {}: {}", request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "La operación viola una restricción de integridad o unicidad de datos"
        );
        problem.setTitle("Conflicto de integridad de datos");
        problem.setType(URI.create("urn:padel:error:integridad-datos"));
        enriquecerMetadatos(problem, request);
        return problem;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail manejarErrorInesperado(Exception ex, HttpServletRequest request) {
        log.error("Error interno no controlado en {}", request.getRequestURI(), ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ha ocurrido un error interno inesperado"
        );
        problem.setTitle("Error interno del servidor");
        problem.setType(URI.create("urn:padel:error:interno"));
        enriquecerMetadatos(problem, request);
        return problem;
    }

    private void enriquecerMetadatos(ProblemDetail problem, HttpServletRequest request) {
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
    }
}
