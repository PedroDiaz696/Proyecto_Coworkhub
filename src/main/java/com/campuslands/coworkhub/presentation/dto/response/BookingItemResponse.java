package com.campuslands.coworkhub.presentation.dto.response;

import java.math.BigDecimal;

public record BookingItemResponse(Long servicioId, String servicio, int cantidad, BigDecimal precioUnitarioAplicado,
                                  BigDecimal subtotal) {
}
