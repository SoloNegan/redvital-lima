package com.datamedica.redvital.evaluacion.application.internal;

public record Recomendacion(int prioridad, IndiceHospital indice, String motivo, String accionSugerida) {
}
