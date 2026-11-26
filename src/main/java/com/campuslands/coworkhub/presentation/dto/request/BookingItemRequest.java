package com.campuslands.coworkhub.presentation.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record BookingItemRequest(
        @Schema(example = "1") @NotNull(message = "El servicio es obligatorio") Long servicioId,
        @Schema(example = "2") @NotNull @Min(value = 1, message = "La cantidad minima es 1") @Max(1000) Integer cantidad) {
}
