package com.datamedica.redvital.evaluacion.domain.services;

import com.datamedica.redvital.evaluacion.domain.model.valueobjects.IndicadoresObra;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Estrategia concreta: IA = 0.35·R + 0.25·D + 0.25·T + 0.15·E (cada variable normalizada a 0-100).
 * <ul>
 *   <li>R: días de retraso / 180 (tope 100)</li>
 *   <li>D: desviación presupuestal en puntos porcentuales (tope 100)</li>
 *   <li>T: días en trámite / 90 (tope 100)</li>
 *   <li>E: 100 si la obra está paralizada; si no, el peso de su etapa</li>
 * </ul>
 */
public class IndicePonderado implements IEstrategiaIndice {

    public static final double PESO_RETRASO = 0.35;
    public static final double PESO_DESVIACION = 0.25;
    public static final double PESO_TRAMITE = 0.25;
    public static final double PESO_ETAPA = 0.15;

    static final double MAX_DIAS_RETRASO = 180.0;
    static final double MAX_DIAS_TRAMITE = 90.0;

    @Override
    public double calcular(IndicadoresObra i) {
        Map<String, Double> c = componentes(i);
        double ia = PESO_RETRASO * c.get("R")
                + PESO_DESVIACION * c.get("D")
                + PESO_TRAMITE * c.get("T")
                + PESO_ETAPA * c.get("E");
        return redondear(ia);
    }

    @Override
    public Map<String, Double> componentes(IndicadoresObra i) {
        Map<String, Double> c = new LinkedHashMap<>();
        c.put("R", redondear(normalizar(i.diasRetraso() / MAX_DIAS_RETRASO * 100)));
        c.put("D", redondear(normalizar(i.desviacionPresupuestal())));
        c.put("T", redondear(normalizar(i.diasEnTramite() / MAX_DIAS_TRAMITE * 100)));
        c.put("E", i.paralizada() ? 100.0 : (double) i.pesoEtapa());
        return c;
    }

    @Override
    public String nombre() {
        return "Índice ponderado v1 (0.35R + 0.25D + 0.25T + 0.15E)";
    }

    private static double normalizar(double valor) {
        return Math.max(0, Math.min(100, valor));
    }

    private static double redondear(double valor) {
        return Math.round(valor * 10.0) / 10.0;
    }
}
