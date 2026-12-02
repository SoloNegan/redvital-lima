package com.datamedica.redvital.evaluacion;

import com.datamedica.redvital.evaluacion.domain.model.valueobjects.IndicadoresObra;
import com.datamedica.redvital.evaluacion.domain.model.valueobjects.NivelCriticidad;
import com.datamedica.redvital.evaluacion.domain.model.valueobjects.ResultadoIndice;
import com.datamedica.redvital.evaluacion.domain.services.CalculadoraIndice;
import com.datamedica.redvital.evaluacion.domain.services.IEstrategiaIndice;
import com.datamedica.redvital.evaluacion.domain.services.IndicePonderado;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CalculadoraIndiceTest {

    @ParameterizedTest(name = "IA {0} -> {1}")
    @CsvSource({"100,ROJO", "75,ROJO", "74.9,NARANJA", "40,NARANJA", "39.9,VERDE", "0,VERDE"})
    void clasificaSegunUmbrales(double ia, NivelCriticidad esperado) {
        assertThat(CalculadoraIndice.clasificar(ia)).isEqualTo(esperado);
    }

    @Test
    void evaluaConLaEstrategiaConfigurada() {
        CalculadoraIndice calculadora = new CalculadoraIndice(new IndicePonderado());
        ResultadoIndice r = calculadora.evaluar(new IndicadoresObra(167, 23.11, 120, 90, true));
        assertThat(r.indice()).isEqualTo(78.3);
        assertThat(r.nivel()).isEqualTo(NivelCriticidad.ROJO);
    }

    @Test
    void permiteCambiarLaEstrategiaEnTiempoDeEjecucion() {
        CalculadoraIndice calculadora = new CalculadoraIndice(new IndicePonderado());
        calculadora.cambiarEstrategia(new IEstrategiaIndice() {
            @Override
            public double calcular(IndicadoresObra indicadores) {
                return indicadores.paralizada() ? 90 : 10;
            }

            @Override
            public String nombre() {
                return "Solo paralización";
            }
        });
        ResultadoIndice r = calculadora.evaluar(new IndicadoresObra(0, 0, 0, 0, true));
        assertThat(r.indice()).isEqualTo(90);
        assertThat(r.estrategia()).isEqualTo("Solo paralización");
    }
}
