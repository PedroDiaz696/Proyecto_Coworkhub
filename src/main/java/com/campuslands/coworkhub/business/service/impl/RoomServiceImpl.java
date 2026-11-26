package com.campuslands.coworkhub.business.service.impl;

import com.campuslands.coworkhub.business.exception.BusinessRuleException;
import com.campuslands.coworkhub.business.exception.ResourceNotFoundException;
import com.campuslands.coworkhub.business.mapper.Mappers;
import com.campuslands.coworkhub.business.service.RoomService;
import com.campuslands.coworkhub.persistence.entity.Equipment;
import com.campuslands.coworkhub.persistence.entity.Location;
import com.campuslands.coworkhub.persistence.entity.Room;
import com.campuslands.coworkhub.persistence.repository.BookingRepository;
import com.campuslands.coworkhub.persistence.repository.EquipmentRepository;
import com.campuslands.coworkhub.persistence.repository.LocationRepository;
import com.campuslands.coworkhub.persistence.repository.RoomRepository;
import com.campuslands.coworkhub.presentation.dto.request.RoomRequest;
import com.campuslands.coworkhub.presentation.dto.response.RoomResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class RoomServiceImpl implements RoomService {

    private final RoomRepository rooms;
    private final LocationRepository locations;
    private final EquipmentRepository equipment;
    private final BookingRepository bookings;

    public RoomServiceImpl(RoomRepository rooms, LocationRepository locations, EquipmentRepository equipment,
                           BookingRepository bookings) {
        this.rooms = rooms;
        this.locations = locations;
        this.equipment = equipment;
        this.bookings = bookings;
    }

    @Override
    public List<RoomResponse> findAll() {
        return toResponses(rooms.findAll());
    }

    @Override
    public List<RoomResponse> findByLocation(Long locationId) {
        return toResponses(rooms.findByLocationId(locationId));
    }

    @Override
    public RoomResponse findById(Long id) {
        return Mappers.toResponse(get(id));
    }

    @Override
    @Transactional
    public RoomResponse create(RoomRequest request) {
        Location location = getLocation(request.sedeId());
        if (rooms.existsByLocationIdAndNameIgnoreCase(location.getId(), request.nombre().trim())) {
            throw duplicated();
        }
        Room room = new Room();
        apply(room, location, request);
        return Mappers.toResponse(rooms.save(room));
    }

    @Override
    @Transactional
    public RoomResponse update(Long id, RoomRequest request) {
        Room room = get(id);
        Location location = getLocation(request.sedeId());
        if (rooms.existsByLocationIdAndNameIgnoreCaseAndIdNot(location.getId(), request.nombre().trim(), id)) {
            throw duplicated();
        }
        apply(room, location, request);
        return Mappers.toResponse(room);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Room room = get(id);
        if (bookings.existsByRoomId(id)) {
            throw new BusinessRuleException("RN-12", "No se puede eliminar una sala que tiene reservas");
        }
        rooms.delete(room);
    }

    private List<RoomResponse> toResponses(List<Room> list) {
        return list.stream().sorted(Comparator.comparing(Room::getId)).map(Mappers::toResponse).toList();
    }

    private Room get(Long id) {
        return rooms.findById(id).orElseThrow(() -> new ResourceNotFoundException("la sala", id));
    }

    private Location getLocation(Long id) {
        return locations.findById(id).orElseThrow(() -> new ResourceNotFoundException("la sede", id));
    }

    private BusinessRuleException duplicated() {
        return new BusinessRuleException("RN-11", "Ya existe una sala con ese nombre en la sede");
    }

    private void apply(Room room, Location location, RoomRequest request) {
        room.setName(request.nombre().trim());
        room.setType(request.tipo());
        room.setCapacity(request.capacidad());
        room.setHourlyRate(request.tarifaPorHora());
        room.setActive(request.activa());
        room.setLocation(location);

        Set<Equipment> selected = new HashSet<>();
        if (request.equipamientoIds() != null) {
            for (Long equipmentId : request.equipamientoIds()) {
                selected.add(equipment.findById(equipmentId)
                        .orElseThrow(() -> new ResourceNotFoundException("el equipamiento", equipmentId)));
            }
        }
        room.setEquipment(selected);
    }
}
