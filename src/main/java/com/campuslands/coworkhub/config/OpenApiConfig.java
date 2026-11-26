package com.campuslands.coworkhub.config;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import com.campuslands.coworkhub.presentation.dto.response.ErrorResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;

//configuracion de Swagger
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI coworkhubOpenApi() {
        return new OpenAPI()
                .info(new Info().title("CoWorkHub API").version("1.0.0")
                        .description("API REST para gestionar reservas de una red de coworking"))
                //esto crea el boton Authorize
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }

    //agrega las respuestas de error a todos los endpoints
    @Bean
    public OpenApiCustomizer errorResponses() {
        Map<String, String> errors = new LinkedHashMap<>();
        errors.put("400", "Datos faltantes o con formato invalido");
        errors.put("401", "Sin token, o token alterado o vencido");
        errors.put("403", "El usuario no tiene permiso");
        errors.put("404", "El recurso no existe");
        errors.put("409", "Regla de negocio violada o dato duplicado");
        return openApi -> {
            ModelConverters.getInstance().read(ErrorResponse.class)
                    .forEach((name, schema) -> openApi.getComponents().addSchemas(name, schema));
            openApi.getPaths().values().forEach(path -> path.readOperations().forEach(operation ->
                    errors.forEach((code, description) -> operation.getResponses().addApiResponse(code,
                            new ApiResponse().description(description).content(new Content().addMediaType(
                                    "application/json", new MediaType().schema(
                                            new Schema<>().$ref("#/components/schemas/ErrorResponse"))))))));
        };
    }
}
