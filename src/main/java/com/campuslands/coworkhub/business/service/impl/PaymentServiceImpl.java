package com.campuslands.coworkhub.business.service.impl;

import com.campuslands.coworkhub.business.exception.BusinessRuleException;
import com.campuslands.coworkhub.business.exception.ResourceNotFoundException;
import com.campuslands.coworkhub.business.mapper.Mappers;
import com.campuslands.coworkhub.business.service.PaymentService;
import com.campuslands.coworkhub.persistence.entity.Booking;
import com.campuslands.coworkhub.persistence.entity.Payment;
import com.campuslands.coworkhub.persistence.enums.BookingStatus;
import com.campuslands.coworkhub.persistence.repository.BookingRepository;
import com.campuslands.coworkhub.persistence.repository.MemberRepository;
import com.campuslands.coworkhub.persistence.repository.PaymentRepository;
import com.campuslands.coworkhub.presentation.dto.request.PaymentRequest;
import com.campuslands.coworkhub.presentation.dto.response.PaymentResponse;
import com.campuslands.coworkhub.presentation.dto.response.PaymentSummaryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository payments;
    private final BookingRepository bookings;
    private final MemberRepository members;
    private final Clock clock;

    public PaymentServiceImpl(PaymentRepository payments, BookingRepository bookings, MemberRepository members, Clock clock) {
        this.payments = payments;
        this.bookings = bookings;
        this.members = members;
        this.clock = clock;
    }

    @Override
    @Transactional
    public PaymentResponse pay(Long bookingId, PaymentRequest request) {
        Booking booking = bookings.findById(bookingId)
            .orElseThrow(() -> new ResourceNotFoundException("la reserva", bookingId));
        //EX-01
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new BusinessRuleException("EX-01", "Solo se paga una reserva completada");
        }
        //EX-02
        if (payments.existsByBookingId(bookingId)) {
            throw new BusinessRuleException("EX-02", "La reserva ya fue pagada");
        }
        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setMethod(request.medioPago());
        payment.setAmount(booking.getTotalCost()); //el valor sale de la reserva, no del cliente
        payment.setCreatedAt(LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS));
        return Mappers.toResponse(payments.save(payment));
    }

    @Override
    public List<PaymentResponse> findByMember(Long memberId) {
        requireMember(memberId);
        return payments.findByBookingMemberIdOrderByCreatedAt(memberId).stream()
            .map(Mappers::toResponse)
            .toList();
    }

    @Override
    public PaymentSummaryResponse summary(Long memberId) {
        requireMember(memberId);
        return new PaymentSummaryResponse(memberId, payments.countByBookingMemberId(memberId),
            payments.totalPaidByMember(memberId).setScale(2, RoundingMode.HALF_UP));
    }

    private void requireMember(Long memberId) {
        if (!members.existsById(memberId)) {
            throw new ResourceNotFoundException("el miembro", memberId);
        }
    }
}
