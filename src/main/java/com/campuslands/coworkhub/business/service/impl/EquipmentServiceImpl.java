package com.campuslands.coworkhub.business.service.impl;

import com.campuslands.coworkhub.business.exception.BusinessRuleException;
import com.campuslands.coworkhub.business.exception.ResourceNotFoundException;
import com.campuslands.coworkhub.business.mapper.Mappers;
import com.campuslands.coworkhub.business.service.EquipmentService;
import com.campuslands.coworkhub.persistence.entity.Equipment;
import com.campuslands.coworkhub.persistence.repository.EquipmentRepository;
import com.campuslands.coworkhub.persistence.repository.RoomRepository;
import com.campuslands.coworkhub.presentation.dto.request.EquipmentRequest;
import com.campuslands.coworkhub.presentation.dto.response.EquipmentResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EquipmentServiceImpl implements EquipmentService {

    private final EquipmentRepository equipment;
    private final RoomRepository rooms;

    public EquipmentServiceImpl(EquipmentRepository equipment, RoomRepository rooms) {
        this.equipment = equipment;
        this.rooms = rooms;
    }

    @Override
    public List<EquipmentResponse> findAll() {
        return equipment.findAll().stream().map(Mappers::toResponse).toList();
    }

    @Override
    public EquipmentResponse findById(Long id) {
        return Mappers.toResponse(get(id));
    }

    @Override
    @Transactional
    public EquipmentResponse create(EquipmentRequest request) {
        if (equipment.existsByNameIgnoreCase(request.nombre().trim())) {
            throw duplicated();
        }
        Equipment entity = new Equipment();
        entity.setName(request.nombre().trim());
        return Mappers.toResponse(equipment.save(entity));
    }

    @Override
    @Transactional
    public EquipmentResponse update(Long id, EquipmentRequest request) {
        Equipment entity = get(id);
        if (equipment.existsByNameIgnoreCaseAndIdNot(request.nombre().trim(), id)) {
            throw duplicated();
        }
        entity.setName(request.nombre().trim());
        return Mappers.toResponse(entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Equipment entity = get(id);
        if (rooms.existsByEquipmentId(id)) {
            throw new BusinessRuleException("RN-12", "No se puede eliminar un equipamiento en uso");
        }
        equipment.delete(entity);
    }

    private Equipment get(Long id) {
        return equipment.findById(id).orElseThrow(() -> new ResourceNotFoundException("el equipamiento", id));
    }

    private BusinessRuleException duplicated() {
        return new BusinessRuleException("RN-11", "Ya existe un equipamiento con ese nombre");
    }
}
