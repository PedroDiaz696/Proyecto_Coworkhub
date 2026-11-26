package com.campuslands.coworkhub.business.rule;

import com.campuslands.coworkhub.business.exception.BusinessRuleException;
import com.campuslands.coworkhub.persistence.entity.Booking;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

//pruebas de los limites exactos de RN-08
class CancellationPolicyTest {

    private final CancellationPolicy policy = new CancellationPolicy();
    private final LocalDateTime now = LocalDateTime.of(2030, 6, 3, 8, 0);

    @Test
    void freeWithExactly24Hours() {
        assertEquals(new BigDecimal("0.00"), policy.feeFor(booking(now.plusHours(24)), now));
    }

    @Test
    void halfWithExactly2Hours() {
        assertEquals(new BigDecimal("40000.00"), policy.feeFor(booking(now.plusHours(2)), now));
    }

    @Test
    void rejectedWithLessThan2Hours() {
        assertThrows(BusinessRuleException.class,
                () -> policy.feeFor(booking(now.plusHours(2).minusMinutes(1)), now));
    }

    private Booking booking(LocalDateTime start) {
        Booking booking = new Booking();
        booking.setStartTime(start);
        booking.setRoomCost(new BigDecimal("80000.00"));
        return booking;
    }
}
