package com.datamedica.redvital.evaluacion.infrastructure.config;

import com.datamedica.redvital.evaluacion.domain.services.CalculadoraIndice;
import com.datamedica.redvital.evaluacion.domain.services.IEstrategiaIndice;
import com.datamedica.redvital.evaluacion.domain.services.IndicePonderado;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Registra la estrategia vigente del índice; el dominio no depende de Spring. */
@Configuration
public class EvaluacionConfig {

    @Bean
    public IEstrategiaIndice estrategiaIndice() {
        return new IndicePonderado();
    }

    @Bean
    public CalculadoraIndice calculadoraIndice(IEstrategiaIndice estrategiaIndice) {
        return new CalculadoraIndice(estrategiaIndice);
    }
}
