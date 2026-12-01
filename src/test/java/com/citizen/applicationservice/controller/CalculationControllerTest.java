
package com.citizen.applicationservice.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculationControllerTest {

    @Test
    void testCalculate() {

        CalculationController controller =
                new CalculationController();

        int result = controller.calculate();

        assertEquals(4, result);
    }
}
