package com.datamedica.redvital.alertas.domain.model.valueobjects;

public enum EstadoAlerta {
    PENDIENTE,
    REVISADA;

    public static EstadoAlerta desdeTexto(String texto) {
        try {
            return EstadoAlerta.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Estado de alerta inválido: " + texto + " (use pendiente o revisada)");
        }
    }
}
