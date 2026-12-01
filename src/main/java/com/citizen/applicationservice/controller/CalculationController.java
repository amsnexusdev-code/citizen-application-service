
package com.citizen.applicationservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CalculationController {

    @GetMapping("/calculate")
    public int calculate() {

        int result = 2 + 2;

        return result;
    }
}
