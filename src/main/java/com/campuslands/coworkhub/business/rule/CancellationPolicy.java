package com.campuslands.coworkhub.business.rule;

import com.campuslands.coworkhub.business.exception.BusinessRuleException;
import com.campuslands.coworkhub.persistence.entity.Booking;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

//RN-08: cuanto se cobra segun la anticipacion
@Component
public class CancellationPolicy {

    private static final Duration FREE_LIMIT = Duration.ofHours(24);
    private static final Duration LAST_LIMIT = Duration.ofHours(2);

    public BigDecimal feeFor(Booking booking, LocalDateTime now) {
        Duration notice = Duration.between(now, booking.getStartTime());
        if (notice.compareTo(LAST_LIMIT) < 0) {
            throw new BusinessRuleException("RN-08",
                    "No se puede cancelar con menos de 2 horas de anticipacion o si ya empezo");
        }
        if (notice.compareTo(FREE_LIMIT) >= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return booking.getRoomCost().multiply(new BigDecimal("0.50")).setScale(2, RoundingMode.HALF_UP);
    }
}
