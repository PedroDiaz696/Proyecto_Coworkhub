package com.campuslands.coworkhub.business.service.impl;

import com.campuslands.coworkhub.business.exception.BusinessRuleException;
import com.campuslands.coworkhub.business.exception.ResourceNotFoundException;
import com.campuslands.coworkhub.business.mapper.Mappers;
import com.campuslands.coworkhub.business.service.MembershipPlanService;
import com.campuslands.coworkhub.persistence.entity.MembershipPlan;
import com.campuslands.coworkhub.persistence.repository.MemberRepository;
import com.campuslands.coworkhub.persistence.repository.MembershipPlanRepository;
import com.campuslands.coworkhub.presentation.dto.request.PlanRequest;
import com.campuslands.coworkhub.presentation.dto.response.PlanResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MembershipPlanServiceImpl implements MembershipPlanService {

    private final MembershipPlanRepository plans;
    private final MemberRepository members;

    public MembershipPlanServiceImpl(MembershipPlanRepository plans, MemberRepository members) {
        this.plans = plans;
        this.members = members;
    }

    @Override
    public List<PlanResponse> findAll() {
        return plans.findAll().stream().map(Mappers::toResponse).toList();
    }

    @Override
    public PlanResponse findById(Long id) {
        return Mappers.toResponse(get(id));
    }

    @Override
    @Transactional
    public PlanResponse create(PlanRequest request) {
        if (plans.existsByNameIgnoreCase(request.nombre().trim())) {
            throw duplicated();
        }
        MembershipPlan plan = new MembershipPlan();
        apply(plan, request);
        return Mappers.toResponse(plans.save(plan));
    }

    @Override
    @Transactional
    public PlanResponse update(Long id, PlanRequest request) {
        MembershipPlan plan = get(id);
        if (plans.existsByNameIgnoreCaseAndIdNot(request.nombre().trim(), id)) {
            throw duplicated();
        }
        apply(plan, request);
        return Mappers.toResponse(plan);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        MembershipPlan plan = get(id);
        if (members.existsByPlanId(id)) {
            throw new BusinessRuleException("RN-12", "No se puede eliminar un plan que tiene miembros");
        }
        plans.delete(plan);
    }

    private MembershipPlan get(Long id) {
        return plans.findById(id).orElseThrow(() -> new ResourceNotFoundException("el plan", id));
    }

    private void apply(MembershipPlan plan, PlanRequest request) {
        plan.setName(request.nombre().trim());
        plan.setIncludedHoursPerMonth(request.horasIncluidasMes());
        plan.setOverageDiscount(request.descuentoExcedente());
        plan.setMaxActiveBookings(request.maxReservasActivas());
    }

    private BusinessRuleException duplicated() {
        return new BusinessRuleException("RN-11", "Ya existe un plan con ese nombre");
    }
}
