package com.campuslands.coworkhub.business.rule;

import com.campuslands.coworkhub.persistence.entity.Booking;
import com.campuslands.coworkhub.persistence.enums.BookingStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

//calculos de horas y dinero, RN-07 y RN-08
@Component
public class CostCalculator {

    public BigDecimal hours(LocalDateTime start, LocalDateTime end) {
        return BigDecimal.valueOf(Duration.between(start, end).toMinutes())
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
    }

    //suma las horas que gastan cupo. una cancelacion a tiempo devuelve las horas
    public BigDecimal consumedHours(List<Booking> bookings) {
        return bookings.stream()
                .filter(this::consumesHours)
                .map(b -> hours(b.getStartTime(), b.getEndTime()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private boolean consumesHours(Booking booking) {
        if (booking.getStatus() != BookingStatus.CANCELLED) {
            return true;
        }
        //cancelada tarde: con menos de 24 horas de anticipacion
        return booking.getCancelledAt() != null
                && booking.getCancelledAt().isAfter(booking.getStartTime().minusHours(24));
    }

    //las horas incluidas son gratis, las excedentes se cobran con descuento
    public BigDecimal roomCost(BigDecimal bookingHours, BigDecimal hoursAlreadyUsed, int includedHours,
                               BigDecimal hourlyRate, int discountPercent) {
        BigDecimal freeLeft = BigDecimal.valueOf(includedHours).subtract(hoursAlreadyUsed).max(BigDecimal.ZERO);
        BigDecimal paidHours = bookingHours.subtract(freeLeft).max(BigDecimal.ZERO);
        BigDecimal factor = BigDecimal.valueOf(100 - discountPercent).movePointLeft(2);
        return paidHours.multiply(hourlyRate).multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    //deja los costos de servicios y total al dia
    public void refreshTotals(Booking booking) {
        BigDecimal services = booking.getItems().stream()
                .map(i -> i.getAppliedUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        booking.setServicesCost(services.setScale(2, RoundingMode.HALF_UP));
        booking.setTotalCost(booking.getRoomCost().add(booking.getServicesCost()));
    }
}
