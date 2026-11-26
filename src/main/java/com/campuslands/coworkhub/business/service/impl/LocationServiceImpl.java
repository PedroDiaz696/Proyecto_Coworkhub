package com.campuslands.coworkhub.business.service.impl;

import com.campuslands.coworkhub.business.exception.BusinessRuleException;
import com.campuslands.coworkhub.business.exception.InvalidRequestException;
import com.campuslands.coworkhub.business.exception.ResourceNotFoundException;
import com.campuslands.coworkhub.business.mapper.Mappers;
import com.campuslands.coworkhub.business.service.LocationService;
import com.campuslands.coworkhub.persistence.entity.Location;
import com.campuslands.coworkhub.persistence.repository.LocationRepository;
import com.campuslands.coworkhub.persistence.repository.RoomRepository;
import com.campuslands.coworkhub.presentation.dto.request.LocationRequest;
import com.campuslands.coworkhub.presentation.dto.response.LocationResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service //marca la clase como la capa de negocio
@Transactional(readOnly = true) //por defecto los metodos solo leen
public class LocationServiceImpl implements LocationService {

    private final LocationRepository locations;
    private final RoomRepository rooms;

    public LocationServiceImpl(LocationRepository locations, RoomRepository rooms) {
        this.locations = locations;
        this.rooms = rooms;
    }

    @Override
    public List<LocationResponse> findAll() {
        return locations.findAll().stream().map(Mappers::toResponse).toList();
    }

    @Override
    public LocationResponse findById(Long id) {
        return Mappers.toResponse(get(id));
    }

    @Override
    @Transactional //escritura: si algo falla se deshace todo
    public LocationResponse create(LocationRequest request) {
        Location location = new Location();
        apply(location, request);
        return Mappers.toResponse(locations.save(location));
    }

    @Override
    @Transactional
    public LocationResponse update(Long id, LocationRequest request) {
        Location location = get(id);
        apply(location, request);
        return Mappers.toResponse(location);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Location location = get(id);
        if (rooms.existsByLocationId(id)) {
            throw new BusinessRuleException("RN-12", "No se puede eliminar una sede que tiene salas");
        }
        locations.delete(location);
    }

    private Location get(Long id) {
        return locations.findById(id).orElseThrow(() -> new ResourceNotFoundException("la sede", id));
    }

    private void apply(Location location, LocationRequest request) {
        if (!request.horaCierre().isAfter(request.horaApertura())) {
            throw new InvalidRequestException("La hora de cierre debe ser posterior a la de apertura");
        }
        location.setName(request.nombre().trim());
        location.setCity(request.ciudad().trim());
        location.setAddress(request.direccion().trim());
        location.setOpeningTime(request.horaApertura());
        location.setClosingTime(request.horaCierre());
    }
}
