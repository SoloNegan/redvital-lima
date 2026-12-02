package com.datamedica.redvital.alertas.domain.services;

import com.datamedica.redvital.alertas.domain.model.aggregates.Alerta;

/** Puerto de salida para avisar al funcionario (correo, SMS o push). */
public interface NotificacionClient {
    void enviar(Alerta alerta);
}
