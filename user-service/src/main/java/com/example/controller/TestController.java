package com.example.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpServerErrorException;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/simulate-failure")
    public String simulateFailure() {
        // Имитация сбоя для тестирования Circuit Breaker
        throw new HttpServerErrorException(
                org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR,
                "Имитация сбоя сервера для тестирования Circuit Breaker"
        );
    }
}