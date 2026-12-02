package com.datamedica.redvital.bdd;

import com.datamedica.redvital.evaluacion.domain.model.valueobjects.IndicadoresObra;
import com.datamedica.redvital.evaluacion.domain.model.valueobjects.ResultadoIndice;
import com.datamedica.redvital.evaluacion.domain.services.CalculadoraIndice;
import com.datamedica.redvital.evaluacion.domain.services.IndicePonderado;
import com.datamedica.redvital.obras.domain.model.valueobjects.TipoEtapa;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;

import static org.assertj.core.api.Assertions.assertThat;

/** Pasos de la HU02 – índice de afectación (patrón Strategy). */
public class IndiceAfectacionSteps {

    private final CalculadoraIndice calculadora = new CalculadoraIndice(new IndicePonderado());
    private int diasRetraso;
    private double desviacion;
    private long diasTramite;
    private ResultadoIndice resultado;
    private IndicadoresObra indicadores;

    @Dado("una obra con {int} días de retraso, {double} puntos de desviación presupuestal y {int} días en trámite")
    public void unaObraCon(int retraso, double desviacion, int tramite) {
        this.diasRetraso = retraso;
        this.desviacion = desviacion;
        this.diasTramite = tramite;
    }

    @Y("la obra se encuentra en la etapa {string} con estado paralizada {string}")
    public void laObraSeEncuentraEnLaEtapa(String etapa, String paralizada) {
        indicadores = new IndicadoresObra(diasRetraso, desviacion, diasTramite,
                TipoEtapa.valueOf(etapa).getPeso(), "si".equalsIgnoreCase(paralizada));
    }

    @Cuando("el sistema calcula el índice de afectación")
    public void elSistemaCalcula() {
        resultado = calculadora.evaluar(indicadores);
    }

    @Entonces("el índice obtenido es {double}")
    public void elIndiceObtenidoEs(double esperado) {
        assertThat(resultado.indice()).isEqualTo(esperado);
    }

    @Y("el semáforo del hospital es {string}")
    public void elSemaforoEs(String semaforo) {
        assertThat(resultado.nivel().name()).isEqualTo(semaforo);
    }
}
