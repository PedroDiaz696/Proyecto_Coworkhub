package com.campuslands.coworkhub.presentation.dto.response;

import com.campuslands.coworkhub.persistence.enums.RoomType;

import java.math.BigDecimal;
import java.util.List;

public record RoomResponse(Long id, String nombre, RoomType tipo, int capacidad, BigDecimal tarifaPorHora,
                           boolean activa, Long sedeId, String sede, List<EquipmentResponse> equipamiento) {
}
