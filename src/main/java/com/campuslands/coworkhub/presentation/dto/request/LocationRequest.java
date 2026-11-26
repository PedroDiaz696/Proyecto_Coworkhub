package com.campuslands.coworkhub.presentation.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;

//un record es una clase corta e inmutable, ideal para DTO
public record LocationRequest(
        @Schema(example = "Sede Centro") @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombre,
        @Schema(example = "Bogota") @NotBlank(message = "La ciudad es obligatoria") @Size(max = 100) String ciudad,
        @Schema(example = "Calle 10 # 5-20") @NotBlank(message = "La direccion es obligatoria") @Size(max = 200) String direccion,
        @Schema(type = "string", example = "07:00") @NotNull(message = "La hora de apertura es obligatoria") LocalTime horaApertura,
        @Schema(type = "string", example = "21:00") @NotNull(message = "La hora de cierre es obligatoria") LocalTime horaCierre) {
}
