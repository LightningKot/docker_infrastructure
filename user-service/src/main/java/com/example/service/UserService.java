package com.example.service;

import com.example.dto.UserRequest;
import com.example.dto.UserResponse;
import com.example.entity.User;
import com.example.repository.UserRep;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.modelmapper.ModelMapper;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;

import org.slf4j.Logger; //
import org.slf4j.LoggerFactory; //

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserRep userRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public UserService(UserRep userRepository, ModelMapper modelMapper) {
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
    }

    // 🔄 Circuit Breaker для получения всех пользователей
    @CircuitBreaker(name = "userService", fallbackMethod = "getAllUsersFallback")
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(user -> modelMapper.map(user, UserResponse.class))
                .collect(Collectors.toList());
    }

    // 🛑 Fallback метод для getAllUsers
    public List<UserResponse> getAllUsersFallback(Exception e) {
        logger.warn("🔄 Circuit Breaker Fallback для getAllUsers(). Ошибка: {}", e.getMessage());
        // Возвращаем пустой список или список с заглушкой
        UserResponse fallbackUser = new UserResponse();
        fallbackUser.setId(0L);
        fallbackUser.setName("Сервис временно недоступен");
        fallbackUser.setEmail("service@unavailable.com");
        //fallbackUser.setStatus("FALLBACK 🔴");
        return List.of(fallbackUser);
    }

    // 🔄 Circuit Breaker для получения пользователя по ID
    @CircuitBreaker(name = "userService", fallbackMethod = "getUserFallback")
    @Retry(name = "userServiceRetry", fallbackMethod = "getUserFallback")
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        logger.info("🔍 Получение пользователя с ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
        return modelMapper.map(user, UserResponse.class);
    }

    // 🛑 Fallback метод для getUserById
    public UserResponse getUserFallback(Long id, Exception e) {
        logger.warn("🔄 Circuit Breaker Fallback для getUserById({}). Ошибка: {}", id, e.getMessage());

        // Возвращаем заглушку или данные по умолчанию
        User fallbackUser = new User();
        fallbackUser.setId(id);
        fallbackUser.setName("Сервис временно недоступен");
        fallbackUser.setEmail("service@unavailable.com");
        //fallbackUser.setStatus("FALLBACK 🔴");

        return modelMapper.map(fallbackUser, UserResponse.class);
    }

    // 🔄 Circuit Breaker для создания пользователя
    @CircuitBreaker(name = "userService", fallbackMethod = "createUserFallback")
    public UserResponse createUser(UserRequest userRequest) {
        // Validate email uniqueness
        if (userRepository.existsByEmail(userRequest.getEmail())) {
            throw new UserAlreadyExistsException("Email already exists: " + userRequest.getEmail());
        }

        User user = modelMapper.map(userRequest, User.class);
        User savedUser = userRepository.save(user);
        return modelMapper.map(savedUser, UserResponse.class);
    }

    // 🛑 Fallback метод для createUser
    public UserResponse createUserFallback(UserResponse userDTO, Exception e) {
        logger.warn("🔄 Circuit Breaker Fallback для createUser(). Ошибка: {}", e.getMessage());

        UserResponse fallbackResponse = new UserResponse();
        fallbackResponse.setName("Не удалось создать пользователя");
        fallbackResponse.setEmail("error@example.com");
        //fallbackResponse.setStatus("CREATION_FAILED 🔴");
        return fallbackResponse;
    }

    public UserResponse updateUser(Long id, UserRequest userRequest) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        // Check if email is being changed and if new email already exists
        if (!existingUser.getEmail().equals(userRequest.getEmail()) &&
                userRepository.existsByEmailAndIdNot(userRequest.getEmail(), id)) {
            throw new UserAlreadyExistsException("Email already exists: " + userRequest.getEmail());
        }

        existingUser.setName(userRequest.getName());
        existingUser.setEmail(userRequest.getEmail());
        existingUser.setAge(userRequest.getAge());

        User updatedUser = userRepository.save(existingUser);
        return modelMapper.map(updatedUser, UserResponse.class);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        return modelMapper.map(user, UserResponse.class);
    }

    @Transactional(readOnly = true)
    public long getUserCount() {
        return userRepository.count();
    }


    // ⏱️ Timeout + Circuit Breaker для медленных операций
    @TimeLimiter(name = "userServiceTimeout")
    @CircuitBreaker(name = "userService", fallbackMethod = "slowOperationFallback")
    public CompletableFuture<String> slowOperation() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Имитация медленной операции
                Thread.sleep(6000); // 6 секунд > timeout в 5 секунд
                return "Медленная операция завершена";
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
    }
    // 🛑 Fallback для медленных операций
    public CompletableFuture<String> slowOperationFallback(Exception e) {
        logger.warn("⏱️ Timeout Fallback для slowOperation(). Ошибка: {}", e.getMessage());
        return CompletableFuture.completedFuture("Опция временно недоступна (Timeout) ⏱️");
    }

}