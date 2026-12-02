package com.datamedica.redvital.evaluacion.interfaces.rest.resources;

import java.time.LocalDateTime;
import java.util.Map;

public record IndiceResource(String hospitalId, String hospital, double indice, String semaforo, String criticidad,
                             String estrategia, String obraId, Map<String, Double> componentes,
                             Map<String, Double> pesos, LocalDateTime calculadoEn) {
}
