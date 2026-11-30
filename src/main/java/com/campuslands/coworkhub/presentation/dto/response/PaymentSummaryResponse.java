package com.campuslands.coworkhub.presentation.dto.response;

import java.math.BigDecimal;

public record PaymentSummaryResponse(Long miembroId, long cantidad, BigDecimal totalPagado) {
}
