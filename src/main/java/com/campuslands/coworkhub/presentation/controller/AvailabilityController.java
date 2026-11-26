package com.campuslands.coworkhub.presentation.controller;

import com.campuslands.coworkhub.business.service.AvailabilityService;
import com.campuslands.coworkhub.presentation.dto.response.RoomResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/disponibilidad")
@Tag(name = "Disponibilidad", description = "Salas libres de una sede")
public class AvailabilityController {

    private final AvailabilityService service;

    public AvailabilityController(AvailabilityService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Buscar salas libres en una fecha y rango horario")
    public List<RoomResponse> find(@RequestParam Long sedeId,
                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaInicio,
                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaFin,
                                   @RequestParam(required = false) Integer capacidadMinima,
                                   @RequestParam(required = false) Set<Long> equipamientoIds) {
        return service.findAvailableRooms(sedeId, fecha, horaInicio, horaFin, capacidadMinima, equipamientoIds);
    }
}
