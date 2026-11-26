package com.campuslands.coworkhub.business.service.impl;

import com.campuslands.coworkhub.business.exception.BusinessRuleException;
import com.campuslands.coworkhub.business.exception.InvalidRequestException;
import com.campuslands.coworkhub.business.exception.ResourceNotFoundException;
import com.campuslands.coworkhub.business.mapper.Mappers;
import com.campuslands.coworkhub.business.rule.BookingRules;
import com.campuslands.coworkhub.business.rule.CancellationPolicy;
import com.campuslands.coworkhub.business.rule.CostCalculator;
import com.campuslands.coworkhub.business.service.BookingService;
import com.campuslands.coworkhub.persistence.entity.AdditionalService;
import com.campuslands.coworkhub.persistence.entity.Booking;
import com.campuslands.coworkhub.persistence.entity.BookingItem;
import com.campuslands.coworkhub.persistence.entity.Member;
import com.campuslands.coworkhub.persistence.entity.MembershipPlan;
import com.campuslands.coworkhub.persistence.entity.Room;
import com.campuslands.coworkhub.persistence.enums.BookingStatus;
import com.campuslands.coworkhub.persistence.repository.AdditionalServiceRepository;
import com.campuslands.coworkhub.persistence.repository.BookingRepository;
import com.campuslands.coworkhub.persistence.repository.MemberRepository;
import com.campuslands.coworkhub.persistence.repository.RoomRepository;
import com.campuslands.coworkhub.presentation.dto.request.BookingItemRequest;
import com.campuslands.coworkhub.presentation.dto.request.BookingRequest;
import com.campuslands.coworkhub.presentation.dto.response.BookingResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Stream;

@Service
@Transactional(readOnly = true)
public class BookingServiceImpl implements BookingService {

    private static final List<BookingStatus> ACTIVE = List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final MemberRepository members;
    private final AdditionalServiceRepository services;
    private final BookingRules rules;
    private final CostCalculator calculator;
    private final CancellationPolicy cancellationPolicy;
    private final Clock clock;

    public BookingServiceImpl(BookingRepository bookings, RoomRepository rooms, MemberRepository members,
                              AdditionalServiceRepository services, BookingRules rules, CostCalculator calculator,
                              CancellationPolicy cancellationPolicy, Clock clock) {
        this.bookings = bookings;
        this.rooms = rooms;
        this.members = members;
        this.services = services;
        this.rules = rules;
        this.calculator = calculator;
        this.cancellationPolicy = cancellationPolicy;
        this.clock = clock;
    }

    //READ_COMMITTED: despues de esperar el bloqueo se ven las reservas que la otra solicitud ya guardo
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BookingResponse create(BookingRequest request) {
        //siempre se bloquea primero el miembro y luego la sala, para evitar bloqueos cruzados
        Member member = members.findByIdForUpdate(request.miembroId())
                .orElseThrow(() -> new ResourceNotFoundException("el miembro", request.miembroId()));
        Room room = rooms.findByIdForUpdate(request.salaId())
                .orElseThrow(() -> new ResourceNotFoundException("la sala", request.salaId()));
        LocalDateTime start = request.inicio();
        LocalDateTime end = request.fin();

        rules.validate(room, member, start, end, request.asistentes());

        //RN-01
        if (bookings.existsOverlap(room.getId(), start, end, ACTIVE)) {
            throw new BusinessRuleException("RN-01", "La sala ya esta reservada en ese horario");
        }
        //RN-06
        MembershipPlan plan = member.getPlan();
        long active = bookings.countByMemberIdAndStatusInAndStartTimeAfter(member.getId(), ACTIVE,
                LocalDateTime.now(clock));
        if (active >= plan.getMaxActiveBookings()) {
            throw new BusinessRuleException("RN-06", "El miembro ya tiene el maximo de reservas activas de su plan");
        }

        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setMember(member);
        booking.setStartTime(start);
        booking.setEndTime(end);
        booking.setAttendees(request.asistentes());
        booking.setStatus(BookingStatus.PENDING);

        //RN-07: costo de la sala segun las horas que ya gasto en ese mes
        YearMonth month = YearMonth.from(start);
        BigDecimal used = calculator.consumedHours(bookings.findByMemberAndPeriod(member.getId(),
                month.atDay(1).atStartOfDay(), month.plusMonths(1).atDay(1).atStartOfDay()));
        booking.setRoomCost(calculator.roomCost(calculator.hours(start, end), used,
                plan.getIncludedHoursPerMonth(), room.getHourlyRate(), plan.getOverageDiscount()));

        if (request.servicios() != null) {
            request.servicios().forEach(item -> addItem(booking, item));
        }
        calculator.refreshTotals(booking);
        return Mappers.toResponse(bookings.save(booking));
    }

    @Override
    public BookingResponse findById(Long id) {
        return Mappers.toResponse(get(id));
    }

    //se usa exactamente un filtro: miembro, sala con fecha, o estado
    @Override
    public List<BookingResponse> search(Long memberId, Long roomId, LocalDate date, BookingStatus status) {
        boolean byRoom = roomId != null || date != null;
        long filters = Stream.of(memberId != null, byRoom, status != null).filter(Boolean::booleanValue).count();
        if (filters != 1 || (byRoom && (roomId == null || date == null))) {
            throw new InvalidRequestException("Use un solo filtro: miembroId, salaId con fecha, o estado");
        }
        List<Booking> result;
        if (memberId != null) {
            result = bookings.findByMemberIdOrderByStartTime(memberId);
        } else if (byRoom) {
            result = bookings.findByRoomAndPeriod(roomId, date.atStartOfDay(), date.plusDays(1).atStartOfDay());
        } else {
            result = bookings.findByStatusOrderByStartTime(status);
        }
        return result.stream().map(Mappers::toResponse).toList();
    }

    @Override
    @Transactional
    public BookingResponse addService(Long bookingId, BookingItemRequest request) {
        Booking booking = get(bookingId);
        requirePendingForServices(booking);
        addItem(booking, request);
        calculator.refreshTotals(booking);
        return Mappers.toResponse(booking);
    }

    @Override
    @Transactional
    public BookingResponse removeService(Long bookingId, Long serviceId) {
        Booking booking = get(bookingId);
        requirePendingForServices(booking);
        BookingItem item = booking.getItems().stream()
                .filter(i -> i.getService().getId().equals(serviceId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("el servicio en la reserva", serviceId));
        booking.removeItem(item); //orphanRemoval lo borra de la base
        calculator.refreshTotals(booking);
        return Mappers.toResponse(booking);
    }

    //RN-09: PENDING -> CONFIRMED -> COMPLETED, o PENDING y CONFIRMED -> CANCELLED
    @Override
    @Transactional
    public BookingResponse confirm(Long id) {
        Booking booking = get(id);
        requireStatus(booking, List.of(BookingStatus.PENDING), "confirmar");
        booking.setStatus(BookingStatus.CONFIRMED);
        return Mappers.toResponse(booking);
    }

    @Override
    @Transactional
    public BookingResponse cancel(Long id) {
        Booking booking = get(id);
        requireStatus(booking, ACTIVE, "cancelar");
        LocalDateTime now = LocalDateTime.now(clock);
        booking.setCancellationFee(cancellationPolicy.feeFor(booking, now));
        booking.setCancelledAt(now);
        booking.setStatus(BookingStatus.CANCELLED);
        return Mappers.toResponse(booking);
    }

    @Override
    @Transactional
    public BookingResponse complete(Long id) {
        Booking booking = get(id);
        requireStatus(booking, List.of(BookingStatus.CONFIRMED), "completar");
        booking.setStatus(BookingStatus.COMPLETED);
        return Mappers.toResponse(booking);
    }

    private Booking get(Long id) {
        return bookings.findDetailById(id).orElseThrow(() -> new ResourceNotFoundException("la reserva", id));
    }

    private void requireStatus(Booking booking, List<BookingStatus> allowed, String action) {
        if (!allowed.contains(booking.getStatus())) {
            throw new BusinessRuleException("RN-09",
                    "No se puede " + action + " una reserva en estado " + booking.getStatus());
        }
    }

    //RN-10
    private void requirePendingForServices(Booking booking) {
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BusinessRuleException("RN-10", "Los servicios solo se cambian con la reserva pendiente");
        }
    }

    private void addItem(Booking booking, BookingItemRequest request) {
        AdditionalService service = services.findById(request.servicioId())
                .orElseThrow(() -> new ResourceNotFoundException("el servicio", request.servicioId()));
        boolean repeated = booking.getItems().stream()
                .anyMatch(i -> i.getService().getId().equals(service.getId()));
        if (repeated) {
            throw new BusinessRuleException("DUPLICADO", "El servicio ya esta en la reserva");
        }
        BookingItem item = new BookingItem();
        item.setService(service);
        item.setQuantity(request.cantidad());
        item.setAppliedUnitPrice(service.getUnitPrice()); //se congela el precio vigente
        booking.addItem(item);
    }
}
