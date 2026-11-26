package com.campuslands.coworkhub.presentation.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public record BookingRequest(
        @Schema(example = "1") @NotNull(message = "La sala es obligatoria") Long salaId,
        @Schema(example = "1") @NotNull(message = "El miembro es obligatorio") Long miembroId,
        @Schema(type = "string", example = "2030-06-03T09:00:00") @NotNull(message = "El inicio es obligatorio") LocalDateTime inicio,
        @Schema(type = "string", example = "2030-06-03T10:00:00") @NotNull(message = "El fin es obligatorio") LocalDateTime fin,
        @Schema(example = "4") @NotNull @Min(value = 1, message = "Debe haber al menos un asistente") Integer asistentes,
        //Valid dentro de la lista valida tambien cada servicio
        List<@NotNull @Valid BookingItemRequest> servicios) {
}
