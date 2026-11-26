package com.campuslands.coworkhub.business.service.impl;

import com.campuslands.coworkhub.business.exception.BusinessRuleException;
import com.campuslands.coworkhub.business.exception.ResourceNotFoundException;
import com.campuslands.coworkhub.business.mapper.Mappers;
import com.campuslands.coworkhub.business.rule.CostCalculator;
import com.campuslands.coworkhub.business.service.MemberService;
import com.campuslands.coworkhub.persistence.entity.Member;
import com.campuslands.coworkhub.persistence.entity.MembershipPlan;
import com.campuslands.coworkhub.persistence.entity.UserAccount;
import com.campuslands.coworkhub.persistence.enums.MemberStatus;
import com.campuslands.coworkhub.persistence.enums.Role;
import com.campuslands.coworkhub.persistence.repository.BookingRepository;
import com.campuslands.coworkhub.persistence.repository.MemberRepository;
import com.campuslands.coworkhub.persistence.repository.MembershipPlanRepository;
import com.campuslands.coworkhub.persistence.repository.UserAccountRepository;
import com.campuslands.coworkhub.presentation.dto.request.MemberCreateRequest;
import com.campuslands.coworkhub.presentation.dto.request.MemberUpdateRequest;
import com.campuslands.coworkhub.presentation.dto.response.ConsumptionResponse;
import com.campuslands.coworkhub.presentation.dto.response.MemberResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class MemberServiceImpl implements MemberService {

    private final MemberRepository members;
    private final MembershipPlanRepository plans;
    private final UserAccountRepository accounts;
    private final BookingRepository bookings;
    private final CostCalculator calculator;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public MemberServiceImpl(MemberRepository members, MembershipPlanRepository plans,
                             UserAccountRepository accounts, BookingRepository bookings,
                             CostCalculator calculator, PasswordEncoder passwordEncoder, Clock clock) {
        this.members = members;
        this.plans = plans;
        this.accounts = accounts;
        this.bookings = bookings;
        this.calculator = calculator;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    public List<MemberResponse> search(String name, MemberStatus status) {
        String filter = name == null || name.isBlank() ? null : name.trim();
        return members.search(filter, status).stream().map(Mappers::toResponse).toList();
    }

    @Override
    public MemberResponse findById(Long id) {
        return Mappers.toResponse(get(id));
    }

    //crea el miembro y su cuenta en una sola transaccion
    @Override
    @Transactional
    public MemberResponse register(MemberCreateRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String document = request.documento().trim();
        String username = request.usuario().trim();
        if (members.existsByDocumentNumber(document)) {
            throw new BusinessRuleException("RN-11", "Ya existe un miembro con ese documento");
        }
        if (members.existsByEmailIgnoreCase(email)) {
            throw new BusinessRuleException("RN-11", "Ya existe un miembro con ese email");
        }
        if (accounts.existsByUsernameIgnoreCase(username)) {
            throw new BusinessRuleException("RN-11", "Ya existe ese nombre de usuario");
        }

        UserAccount account = new UserAccount();
        account.setUsername(username);
        account.setPassword(passwordEncoder.encode(request.contrasena())); //nunca se guarda en texto plano
        account.setRole(Role.MEMBER);

        Member member = new Member();
        member.setDocumentNumber(document);
        member.setFullName(request.nombreCompleto().trim());
        member.setEmail(email);
        member.setStatus(MemberStatus.ACTIVE);
        member.setPlan(getPlan(request.planId()));
        member.setUserAccount(account);
        return Mappers.toResponse(members.save(member));
    }

    @Override
    @Transactional
    public MemberResponse update(Long id, MemberUpdateRequest request) {
        Member member = get(id);
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (members.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new BusinessRuleException("RN-11", "Ya existe un miembro con ese email");
        }
        member.setFullName(request.nombreCompleto().trim());
        member.setEmail(email);
        member.setPlan(getPlan(request.planId()));
        return Mappers.toResponse(member); //Hibernate guarda los cambios al terminar la transaccion
    }

    @Override
    @Transactional
    public MemberResponse changeStatus(Long id, MemberStatus status) {
        Member member = get(id);
        member.setStatus(status);
        return Mappers.toResponse(member);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Member member = get(id);
        if (bookings.existsByMemberId(id)) {
            throw new BusinessRuleException("RN-12", "No se puede eliminar un miembro que tiene reservas");
        }
        members.delete(member); //por el cascade tambien se borra su cuenta
    }

    @Override
    public ConsumptionResponse consumption(Long id, YearMonth month) {
        Member member = get(id);
        YearMonth period = month == null ? YearMonth.now(clock) : month;
        BigDecimal used = calculator.consumedHours(bookings.findByMemberAndPeriod(id,
                period.atDay(1).atStartOfDay(), period.plusMonths(1).atDay(1).atStartOfDay()));
        MembershipPlan plan = member.getPlan();
        BigDecimal included = BigDecimal.valueOf(plan.getIncludedHoursPerMonth()).setScale(2);
        used = used.setScale(2);
        return new ConsumptionResponse(id, period.toString(), included, used,
                included.subtract(used).max(BigDecimal.ZERO.setScale(2)),
                used.subtract(included).max(BigDecimal.ZERO.setScale(2)));
    }

    private Member get(Long id) {
        return members.findById(id).orElseThrow(() -> new ResourceNotFoundException("el miembro", id));
    }

    private MembershipPlan getPlan(Long id) {
        return plans.findById(id).orElseThrow(() -> new ResourceNotFoundException("el plan", id));
    }
}
