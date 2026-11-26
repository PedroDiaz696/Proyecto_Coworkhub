package com.campuslands.coworkhub.presentation.dto.request;

import com.campuslands.coworkhub.persistence.enums.RoomType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Set;

public record RoomRequest(
        @Schema(example = "Sala Andes") @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombre,
        @NotNull(message = "El tipo es obligatorio") RoomType tipo,
        @Schema(example = "8") @NotNull(message = "La capacidad es obligatoria") @Min(value = 1, message = "La capacidad minima es 1") Integer capacidad,
        @Schema(example = "40000.00") @NotNull(message = "La tarifa es obligatoria") @Positive(message = "La tarifa debe ser positiva") @Digits(integer = 8, fraction = 2) BigDecimal tarifaPorHora,
        @NotNull(message = "Indique si la sala esta activa") Boolean activa,
        @Schema(example = "1") @NotNull(message = "La sede es obligatoria") Long sedeId,
        @Schema(example = "[1, 2]") Set<Long> equipamientoIds) {
}
