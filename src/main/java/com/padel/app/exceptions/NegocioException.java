package com.padel.app.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class NegocioException extends RuntimeException {

    private final HttpStatus status;

    public NegocioException(String mensaje) {
        this(mensaje, HttpStatus.BAD_REQUEST);
    }

    public NegocioException(String mensaje, HttpStatus status) {
        super(mensaje);
        this.status = status;
    }

    public NegocioException(String mensaje, HttpStatus status, Throwable causa) {
        super(mensaje, causa);
        this.status = status;
    }
}
