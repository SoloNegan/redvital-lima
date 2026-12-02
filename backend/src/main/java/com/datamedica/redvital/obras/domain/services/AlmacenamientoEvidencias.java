package com.datamedica.redvital.obras.domain.services;

import java.io.InputStream;

/**
 * Puerto para guardar los archivos de evidencia fuera de la base de datos.
 * En desarrollo se usa el disco local; en producción se reemplaza por un adaptador S3.
 */
public interface AlmacenamientoEvidencias {
    /** Guarda el archivo y devuelve la ruta o clave con la que se puede recuperar. */
    String guardar(String obraId, String nombreArchivo, InputStream contenido);
}
