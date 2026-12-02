package com.datamedica.redvital.evaluacion;

import com.datamedica.redvital.evaluacion.domain.model.valueobjects.IndicadoresObra;
import com.datamedica.redvital.evaluacion.domain.services.IndicePonderado;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IndicePonderadoTest {

    private final IndicePonderado estrategia = new IndicePonderado();

    @Test
    @DisplayName("Aplica los pesos 0.35R + 0.25D + 0.25T + 0.15E sobre variables normalizadas")
    void calculaIndicePonderado() {
        // R = 90/180 = 50 ; D = 20 ; T = 45/90 = 50 ; E = 60 (asignación presupuestal)
        IndicadoresObra i = new IndicadoresObra(90, 20.0, 45, 60, false);
        assertThat(estrategia.calcular(i)).isEqualTo(44.0);
    }

    @Test
    @DisplayName("Una obra paralizada con todas las variables al máximo obtiene 100")
    void obraParalizadaAlMaximo() {
        IndicadoresObra i = new IndicadoresObra(400, 150.0, 365, 20, true);
        assertThat(estrategia.calcular(i)).isEqualTo(100.0);
        assertThat(estrategia.componentes(i)).containsEntry("E", 100.0).containsEntry("R", 100.0);
    }

    @Test
    @DisplayName("Una obra al día y sin trámites pendientes obtiene solo el peso de su etapa")
    void obraSinProblemas() {
        IndicadoresObra i = new IndicadoresObra(0, 0.0, 0, 20, false);
        assertThat(estrategia.calcular(i)).isEqualTo(3.0);
    }

    @Test
    @DisplayName("Devuelve el valor normalizado de cada variable")
    void devuelveComponentes() {
        Map<String, Double> c = estrategia.componentes(new IndicadoresObra(167, 23.11, 120, 90, true));
        assertThat(c).containsOnlyKeys("R", "D", "T", "E");
        assertThat(c.get("R")).isEqualTo(92.8);
        assertThat(c.get("D")).isEqualTo(23.1);
        assertThat(c.get("T")).isEqualTo(100.0);
    }

    @Test
    @DisplayName("Rechaza indicadores negativos")
    void rechazaNegativos() {
        assertThatThrownBy(() -> new IndicadoresObra(-1, 0, 0, 0, false))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
