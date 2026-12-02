package com.datamedica.redvital.alertas.infrastructure.notificaciones;

import com.datamedica.redvital.alertas.domain.model.aggregates.Alerta;
import com.datamedica.redvital.alertas.domain.services.NotificacionClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Adaptador de desarrollo: registra la notificación en el log (en producción, servicio de correo). */
@Component
public class NotificacionLogClient implements NotificacionClient {

    private static final Logger log = LoggerFactory.getLogger(NotificacionLogClient.class);

    @Override
    public void enviar(Alerta alerta) {
        log.info("[ALERTA {}] {} - {} (IA {})", alerta.getSeveridad().getEtiqueta(), alerta.getHospitalNombre(),
                alerta.getMensaje(), alerta.getIndice());
    }
}
