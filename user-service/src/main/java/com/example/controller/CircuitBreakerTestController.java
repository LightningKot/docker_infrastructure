package com.example.controller;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpServerErrorException;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/api/circuit-breaker-test")
public class CircuitBreakerTestController {

    private static final Logger logger = LoggerFactory.getLogger(CircuitBreakerTestController.class);
    private final AtomicInteger requestCount = new AtomicInteger(0);
    private final Random random = new Random();

    // 🧪 Тест 1: Имитация случайных сбоев
    @GetMapping("/random-failure")
    @CircuitBreaker(name = "userService", fallbackMethod = "randomFailureFallback")
    public String randomFailure() {
        int count = requestCount.incrementAndGet();
        logger.info("🧪 Запрос #{} к /random-failure", count);

        // 50% вероятность сбоя
        if (random.nextBoolean()) {
            logger.error("🔴 Имитация сбоя в запросе #{}", count);
            throw new HttpServerErrorException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Случайный сбой для тестирования Circuit Breaker"
            );
        }

        return "✅ Успешный ответ для запроса #" + count;
    }

    public String randomFailureFallback(Exception e) {
        logger.warn("🔄 Fallback для randomFailure: {}", e.getMessage());
        return "🔄 Fallback: Сервис временно недоступен (Circuit Breaker сработал)";
    }

    // 🧪 Тест 2: Имитация последовательных сбоев
    @GetMapping("/sequential-failure")
    @CircuitBreaker(name = "userService", fallbackMethod = "sequentialFailureFallback")
    public String sequentialFailure() {
        int count = requestCount.incrementAndGet();
        logger.info("🧪 Запрос #{} к /sequential-failure", count);

        // Первые 5 запросов всегда падают, затем работают нормально
        if (count <= 5) {
            logger.error("🔴 Последовательный сбой #{}", count);
            throw new HttpServerErrorException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Последовательный сбой #" + count
            );
        }

        return "✅ Успех после серии сбоев. Запрос #" + count;
    }

    public String sequentialFailureFallback(Exception e) {
        logger.warn("🔄 Fallback для sequentialFailure: {}", e.getMessage());
        return "🔄 Fallback: Превышен лимит ошибок. Запрос #" + requestCount.get();
    }

    // 🧪 Тест 3: Медленный ответ (Timeout тестирование)
    @GetMapping("/slow-response")
    @CircuitBreaker(name = "userService", fallbackMethod = "slowResponseFallback")
    public String slowResponse() throws InterruptedException {
        int count = requestCount.incrementAndGet();
        logger.info("🧪 Медленный запрос #{}", count);

        // Имитация медленного ответа (8 секунд)
        Thread.sleep(8000);

        return "✅ Медленный ответ завершен #" + count;
    }

    public String slowResponseFallback(Exception e) {
        logger.warn("⏱️ Timeout Fallback для slowResponse: {}", e.getMessage());
        return "⏱️ Fallback: Превышено время ожидания ответа";
    }

    // 🧪 Тест 4: Контролируемый сбой по параметру
    @GetMapping("/controlled-failure")
    @CircuitBreaker(name = "userService", fallbackMethod = "controlledFailureFallback")
    public String controlledFailure(@RequestParam(defaultValue = "false") boolean fail) {
        int count = requestCount.incrementAndGet();
        logger.info("🧪 Контролируемый запрос #{}", count);

        if (fail) {
            logger.error("🔴 Контролируемый сбой #{}", count);
            throw new HttpServerErrorException(
                    HttpStatus.BAD_GATEWAY,
                    "Контролируемый сбой по запросу"
            );
        }

        return "✅ Нормальный ответ #" + count;
    }

    public String controlledFailureFallback(boolean fail, Exception e) {
        logger.warn("🔄 Fallback для controlledFailure: {}", e.getMessage());
        return "🔄 Fallback: Контролируемый сбой обработан";
    }

    // 🧪 Тест 5: Сброс счетчика для повторного тестирования
    @PostMapping("/reset")
    public String resetCounter() {
        int previous = requestCount.get();
        requestCount.set(0);
        logger.info("🔄 Сброс счетчика запросов: {} -> 0", previous);
        return "✅ Счетчик сброшен. Было: " + previous + ", стало: 0";
    }

    // 🧪 Тест 6: Статус Circuit Breaker
    @GetMapping("/status")
    public String getStatus() {
        return """
            📊 Статус тестового контроллера:
            📈 Всего запросов: %d
            🧪 Доступные тесты:
              - /random-failure      (50%% сбоев)
              - /sequential-failure  (первые 5 сбоев)
              - /slow-response       (timeout 8s)
              - /controlled-failure?fail=true
              - /reset              (сброс счетчика)
            """.formatted(requestCount.get());
    }
}