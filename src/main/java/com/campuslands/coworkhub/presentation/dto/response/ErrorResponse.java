package com.campuslands.coworkhub.presentation.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

//cuerpo unico para todos los errores
public record ErrorResponse(
        @Schema(example = "La sala ya esta reservada en ese horario") String error,
        @Schema(example = "RN-01") String codigo,
        @Schema(example = "2030-06-03T13:00:00Z") String timestamp) {
}
