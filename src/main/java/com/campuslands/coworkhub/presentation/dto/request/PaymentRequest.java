package com.campuslands.coworkhub.presentation.dto.request;

import com.campuslands.coworkhub.persistence.enums.PaymentMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

//el valor no se pide, lo asigna el sistema
public record PaymentRequest(
        @Schema(example = "CARD") @NotNull(message = "El medio de pago es obligatorio") PaymentMethod medioPago) {
}
