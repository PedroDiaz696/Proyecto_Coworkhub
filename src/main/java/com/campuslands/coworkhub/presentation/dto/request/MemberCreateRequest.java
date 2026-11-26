package com.campuslands.coworkhub.presentation.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MemberCreateRequest(
        @Schema(example = "1098765432") @NotBlank(message = "El documento es obligatorio") @Size(max = 30) String documento,
        @Schema(example = "Marta Ruiz") @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombreCompleto,
        @Schema(example = "marta@correo.com") @NotBlank @Email(message = "El email no es valido") @Size(max = 150) String email,
        @Schema(example = "1") @NotNull(message = "El plan es obligatorio") Long planId,
        @Schema(example = "marta") @NotBlank(message = "El usuario es obligatorio") @Size(max = 50) String usuario,
        @Schema(example = "marta123") @NotBlank @Size(min = 6, max = 60, message = "La contrasena debe tener entre 6 y 60 caracteres") String contrasena) {
}
