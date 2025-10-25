package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApp {
    public static void main(String[] args) {
        SpringApplication.run(GatewayApp.class, args);
    }
    @RestController
    class FallbackController{

        @GetMapping("/circuit-breaker")
        public ResponseEntity<Map<String, Object>> circuitBreakerFallback() {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "CIRCUIT_BREAKER_ACTIVATED 🔴");
            response.put("message", "Circuit Breaker сработал! User Service временно недоступен");
            response.put("timestamp", java.time.LocalDateTime.now().toString());
            response.put("recoveryTime", "Попробуйте через 10 секунд");
            response.put("fallbackSource", "API Gateway");

            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
        }

        @GetMapping("/fallback/user-service")
        public ResponseEntity<String> userServiceFallback(){
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Qwerty 123");
        }
    }
}