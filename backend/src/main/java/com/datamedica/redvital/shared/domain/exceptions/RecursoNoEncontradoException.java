package com.datamedica.redvital.shared.domain.exceptions;

/** Se lanza cuando un recurso solicitado no existe (HTTP 404). */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String recurso, Object id) {
        super(recurso + " con identificador '" + id + "' no existe");
    }
}
