package com.campuslands.coworkhub.presentation.dto.response;

import com.campuslands.coworkhub.persistence.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(Long id, Long salaId, String sala, Long miembroId, String miembro,
                              LocalDateTime inicio, LocalDateTime fin, int asistentes, BookingStatus estado,
                              BigDecimal costoSala, BigDecimal costoServicios, BigDecimal costoTotal,
                              BigDecimal cargoCancelacion, List<BookingItemResponse> servicios) {
}
