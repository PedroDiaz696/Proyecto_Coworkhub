package com.campuslands.coworkhub.business.service.impl;

import com.campuslands.coworkhub.business.exception.InvalidRequestException;
import com.campuslands.coworkhub.business.exception.ResourceNotFoundException;
import com.campuslands.coworkhub.business.mapper.Mappers;
import com.campuslands.coworkhub.business.service.AvailabilityService;
import com.campuslands.coworkhub.persistence.entity.Equipment;
import com.campuslands.coworkhub.persistence.entity.Location;
import com.campuslands.coworkhub.persistence.enums.BookingStatus;
import com.campuslands.coworkhub.persistence.repository.LocationRepository;
import com.campuslands.coworkhub.persistence.repository.RoomRepository;
import com.campuslands.coworkhub.presentation.dto.response.RoomResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AvailabilityServiceImpl implements AvailabilityService {

    private final RoomRepository rooms;
    private final LocationRepository locations;

    public AvailabilityServiceImpl(RoomRepository rooms, LocationRepository locations) {
        this.rooms = rooms;
        this.locations = locations;
    }

    @Override
    public List<RoomResponse> findAvailableRooms(Long locationId, LocalDate date, LocalTime start, LocalTime end,
                                                 Integer minCapacity, Set<Long> equipmentIds) {
        if (!end.isAfter(start)) {
            throw new InvalidRequestException("horaFin debe ser posterior a horaInicio");
        }
        Location location = locations.findById(locationId)
                .orElseThrow(() -> new ResourceNotFoundException("la sede", locationId));
        //fuera del horario de la sede no hay salas libres
        if (start.isBefore(location.getOpeningTime()) || end.isAfter(location.getClosingTime())) {
            return List.of();
        }
        int capacity = minCapacity == null ? 0 : minCapacity;
        return rooms.findAvailable(locationId, capacity, date.atTime(start), date.atTime(end),
                        List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED))
                .stream()
                //la sala debe tener todo el equipo pedido
                .filter(room -> equipmentIds == null || room.getEquipment().stream()
                        .map(Equipment::getId)
                        .collect(Collectors.toSet())
                        .containsAll(equipmentIds))
                .map(Mappers::toResponse)
                .toList();
    }
}
