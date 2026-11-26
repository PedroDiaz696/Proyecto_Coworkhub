package com.campuslands.coworkhub.presentation.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;

public record LocationResponse(Long id, String nombre, String ciudad, String direccion,
                               @Schema(type = "string", example = "07:00:00") LocalTime horaApertura,
                               @Schema(type = "string", example = "21:00:00") LocalTime horaCierre) {
}
