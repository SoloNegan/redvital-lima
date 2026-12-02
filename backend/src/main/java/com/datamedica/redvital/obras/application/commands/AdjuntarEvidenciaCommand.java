package com.datamedica.redvital.obras.application.commands;

import java.io.InputStream;

public record AdjuntarEvidenciaCommand(String nombreArchivo, String tipoContenido, long tamanoBytes,
                                       InputStream contenido, String descripcion) {
}
