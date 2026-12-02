package com.datamedica.redvital.obras.interfaces.rest.resources;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EntidadResponsableResource(@NotBlank @Size(max = 150) String contratista,
                                         @Size(max = 150) String supervisor) {
}
