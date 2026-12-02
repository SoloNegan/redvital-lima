package com.datamedica.redvital.evaluacion.interfaces.rest.resources;

import java.math.BigDecimal;

public record RankingItemResource(int posicion, String hospitalId, String nombre, String nombreCorto,
                                  String distrito, String zona, String diris, String nivel, double indice,
                                  String semaforo, String criticidad, int diasRetraso, BigDecimal presupuesto,
                                  String problemaPrincipal, int poblacion, int mapaX, int mapaY,
                                  String obraId, int totalObras) {
}
