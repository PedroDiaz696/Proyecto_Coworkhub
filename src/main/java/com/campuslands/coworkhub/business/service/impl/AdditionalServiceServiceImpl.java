package com.campuslands.coworkhub.business.service.impl;

import com.campuslands.coworkhub.business.exception.BusinessRuleException;
import com.campuslands.coworkhub.business.exception.ResourceNotFoundException;
import com.campuslands.coworkhub.business.mapper.Mappers;
import com.campuslands.coworkhub.business.service.AdditionalServiceService;
import com.campuslands.coworkhub.persistence.entity.AdditionalService;
import com.campuslands.coworkhub.persistence.repository.AdditionalServiceRepository;
import com.campuslands.coworkhub.persistence.repository.BookingItemRepository;
import com.campuslands.coworkhub.presentation.dto.request.ServiceRequest;
import com.campuslands.coworkhub.presentation.dto.response.ServiceResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AdditionalServiceServiceImpl implements AdditionalServiceService {

    private final AdditionalServiceRepository services;
    private final BookingItemRepository items;

    public AdditionalServiceServiceImpl(AdditionalServiceRepository services, BookingItemRepository items) {
        this.services = services;
        this.items = items;
    }

    @Override
    public List<ServiceResponse> findAll() {
        return services.findAll().stream().map(Mappers::toResponse).toList();
    }

    @Override
    public ServiceResponse findById(Long id) {
        return Mappers.toResponse(get(id));
    }

    @Override
    @Transactional
    public ServiceResponse create(ServiceRequest request) {
        if (services.existsByNameIgnoreCase(request.nombre().trim())) {
            throw duplicated();
        }
        AdditionalService entity = new AdditionalService();
        apply(entity, request);
        return Mappers.toResponse(services.save(entity));
    }

    @Override
    @Transactional
    public ServiceResponse update(Long id, ServiceRequest request) {
        AdditionalService entity = get(id);
        if (services.existsByNameIgnoreCaseAndIdNot(request.nombre().trim(), id)) {
            throw duplicated();
        }
        apply(entity, request);
        return Mappers.toResponse(entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        AdditionalService entity = get(id);
        if (items.existsByServiceId(id)) {
            throw new BusinessRuleException("RN-12", "No se puede eliminar un servicio usado en reservas");
        }
        services.delete(entity);
    }

    private AdditionalService get(Long id) {
        return services.findById(id).orElseThrow(() -> new ResourceNotFoundException("el servicio", id));
    }

    private void apply(AdditionalService entity, ServiceRequest request) {
        entity.setName(request.nombre().trim());
        entity.setUnitPrice(request.precioUnitario());
    }

    private BusinessRuleException duplicated() {
        return new BusinessRuleException("RN-11", "Ya existe un servicio con ese nombre");
    }
}
