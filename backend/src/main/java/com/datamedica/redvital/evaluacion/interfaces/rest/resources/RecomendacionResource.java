package com.datamedica.redvital.evaluacion.interfaces.rest.resources;

public record RecomendacionResource(int prioridad, String hospitalId, String hospital, String diris, double indice,
                                    int poblacion, String obraId, String motivo, String accionSugerida) {
}
