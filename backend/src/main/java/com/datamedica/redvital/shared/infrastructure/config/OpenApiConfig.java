package com.datamedica.redvital.shared.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentación OpenAPI disponible en /swagger-ui.html */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI redVitalOpenApi() {
        final String esquema = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("RedVital Lima API")
                        .version("v1")
                        .description("API REST de DataMédica para el monitoreo de obras hospitalarias, "
                                + "el cálculo del índice de afectación, el ranking de hospitales y las alertas.")
                        .contact(new Contact().name("DataMédica")))
                .addSecurityItem(new SecurityRequirement().addList(esquema))
                .components(new Components().addSecuritySchemes(esquema,
                        new SecurityScheme().name(esquema).type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }
}
