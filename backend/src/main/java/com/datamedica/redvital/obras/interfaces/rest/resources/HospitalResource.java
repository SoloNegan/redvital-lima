package com.datamedica.redvital.obras.interfaces.rest.resources;

public record HospitalResource(String id, String nombre, String nombreCorto, String distrito, String zona,
                               String diris, String nivel, int poblacion, String problemaPrincipal,
                               int mapaX, int mapaY) {
}
