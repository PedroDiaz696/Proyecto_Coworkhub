package com.campuslands.coworkhub.presentation.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PlanRequest(
        @Schema(example = "Profesional") @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombre,
        @Schema(example = "10") @NotNull @Min(0) Integer horasIncluidasMes,
        @Schema(example = "20") @NotNull @Min(0) @Max(100) Integer descuentoExcedente,
        @Schema(example = "3") @NotNull @Min(1) Integer maxReservasActivas) {
}
