package com.campuslands.coworkhub.business.rule;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

//pruebas de RN-07 sin necesidad de base de datos
class CostCalculatorTest {

    private final CostCalculator calculator = new CostCalculator();

    @Test
    void includedHoursAreFree() {
        assertCost("0.00", "2", "0", 10);
    }

    @Test
    void onlyExtraHoursArePaidWithDiscount() {
        //quedan 1 hora gratis: se paga 1 hora de 40000 con 20% de descuento
        assertCost("32000.00", "2", "9", 10);
    }

    @Test
    void everythingIsPaidWhenThePlanIsUsedUp() {
        assertCost("64000.00", "2", "12", 10);
    }

    private void assertCost(String expected, String hours, String used, int included) {
        BigDecimal cost = calculator.roomCost(new BigDecimal(hours), new BigDecimal(used), included,
                new BigDecimal("40000"), 20);
        assertEquals(new BigDecimal(expected), cost);
    }
}
