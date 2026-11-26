package com.campuslands.coworkhub.presentation.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MemberUpdateRequest(
        @Schema(example = "Marta Ruiz Diaz") @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombreCompleto,
        @Schema(example = "marta.ruiz@correo.com") @NotBlank @Email(message = "El email no es valido") @Size(max = 150) String email,
        @Schema(example = "2") @NotNull(message = "El plan es obligatorio") Long planId) {
}
