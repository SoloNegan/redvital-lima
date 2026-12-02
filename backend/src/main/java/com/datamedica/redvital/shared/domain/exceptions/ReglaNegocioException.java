package com.datamedica.redvital.shared.domain.exceptions;

/** Se lanza cuando se viola una regla de negocio o invariante del dominio (HTTP 400). */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
