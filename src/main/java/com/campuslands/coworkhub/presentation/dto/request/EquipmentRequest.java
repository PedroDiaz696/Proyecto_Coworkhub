package com.campuslands.coworkhub.presentation.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EquipmentRequest(
        @Schema(example = "Proyector") @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombre) {
}
