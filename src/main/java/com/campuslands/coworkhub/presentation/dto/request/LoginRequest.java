package com.campuslands.coworkhub.presentation.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(example = "admin") @NotBlank(message = "El usuario es obligatorio") String usuario,
        @Schema(example = "admin123") @NotBlank(message = "La contrasena es obligatoria") String contrasena) {
}
