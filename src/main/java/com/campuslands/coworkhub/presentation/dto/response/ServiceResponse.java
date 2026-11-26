package com.campuslands.coworkhub.presentation.dto.response;

import java.math.BigDecimal;

public record ServiceResponse(Long id, String nombre, BigDecimal precioUnitario) {
}
