package com.campuslands.coworkhub.presentation.dto.response;

public record PlanResponse(Long id, String nombre, int horasIncluidasMes, int descuentoExcedente,
                           int maxReservasActivas) {
}
