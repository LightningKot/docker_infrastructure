package com.example.controller;

import com.example.dto.BaseResponse;
import com.example.dto.UserRequest;
import com.example.dto.UserResource;
import com.example.dto.UserResponse;
import com.example.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.Link;
import java.util.List;
import com.example.dto.*;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.web.bind.annotation.*;
import java.util.stream.Collectors;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/qwe_api/manage_users")
@Tag(name = "\uD83D\uDCCC Юзер контроллер", description = "\uD83D\uDCCE User-service API")
public class UserController {
    @Autowired
    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

//    @Operation(
//            summary = "\uD83D\uDD88 Получить всех пользователей",
//            description = "Возвращает список всех пользователей в системе"
//    )
//    @ApiResponse(
//            responseCode = "200",
//            description = "Список пользователей успешно получен"
//    )
//    @GetMapping
//    public ResponseEntity<List<UserResponse>> getAllUsers() {
//        List<UserResponse> users = userService.getAllUsers();
//        return ResponseEntity.ok(users);
//    }

    @Operation(
            summary = "\uD83D\uDC40Получить всех пользователей",
            description = "Возвращает список всех пользователей с HATEOAS ссылками"
    )
    @ApiResponse(responseCode = "200", description = "☑\uFE0Fgood Список пользователей успешно получен")
    @GetMapping
    public ResponseEntity<BaseResponse<CollectionModel<UserResource>>> getAllUsers() {
        List<UserResponse> userResponses = userService.getAllUsers();

        // Конвертируем в ресурсы
        List<UserResource> userResources = userResponses.stream()
                .map(this::convertToResource)
                .collect(Collectors.toList());

        // Создаем коллекцию с ресурсами
        CollectionModel<UserResource> collection = CollectionModel.of(userResources);

        // HATEOAS ссылки для коллекции
        List<Link> collectionLinks = List.of(
                linkTo(methodOn(UserController.class).getAllUsers()).withSelfRel(),
                linkTo(methodOn(UserController.class).createUser(null)).withRel("create-user")
        );

        // Добавляем ссылки к коллекции (правильный способ)
        collection.add(collectionLinks);

        BaseResponse<CollectionModel<UserResource>> response = BaseResponse.success(
                collection,
                "✅ Пользователи были успешно восстановлены\n",
                null
        );

        return ResponseEntity.ok(response);
    }

//    @GetMapping("/{id}")
//    @Operation( summary = "Получить пользователя по ID", description = "Возвращает информацию о пользователе по его ID")
//    @ApiResponses(value = {
//            @ApiResponse(
//                    responseCode = "200",
//                    description = "Пользователь найден",
//                    content = @Content(schema = @Schema(implementation = BaseResponse.class))
//            ),
//            @ApiResponse(
//                    responseCode = "404",
//                    description = "Пользователь не найден"
//            )
//    })
//    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
//        UserResponse user = userService.getUserById(id);
//        UserResource userResource = convertToResource(user);
////        return ResponseEntity.ok(user);
//        // HATEOAS ссылки
//        List<Link> links = List.of(
//                linkTo(methodOn(UserController.class).getUserById(id)).withSelfRel(),
//                linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users"),
//                linkTo(methodOn(UserController.class).updateUser(id, null)).withRel("update"),
//                linkTo(methodOn(UserController.class).deleteUser(id)).withRel("delete"),
//                linkTo(methodOn(UserController.class).getUserByEmail(userResource.getEmail())).withRel("by-email"),
//                linkTo(methodOn(UserController.class).createUser(null)).withRel("create-user")
//        );
//
//        BaseResponse<UserResource> response = BaseResponse.success(
//                userResource,
//                "User retrieved successfully",
//                links
//        );
//
//        return ResponseEntity.ok(userResource);
//    }

    @Operation(
            summary = "\uD83D\uDD22 Получить пользователя по ID",
            description = "Возвращает информацию о пользователе с HATEOAS ссылками для навигации"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "☑\uFE0F Пользователь найден",
                    content = @Content(schema = @Schema(implementation = BaseResponse.class))
            ),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<UserResource>> getUserById(
            @Parameter(description = "ID пользователя", required = true, example = "1")
            @PathVariable Long id) {

        UserResponse userResponse = userService.getUserById(id);
        UserResource userResource = convertToResource(userResponse);

        // HATEOAS ссылки
        List<Link> links = List.of(
                linkTo(methodOn(UserController.class).getUserById(id)).withSelfRel(),
                linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users"),
                linkTo(methodOn(UserController.class).updateUser(id, null)).withRel("update"),
                linkTo(methodOn(UserController.class).deleteUser(id)).withRel("delete"),
                linkTo(methodOn(UserController.class).getUserByEmail(userResource.getEmail())).withRel("by-email"),
                linkTo(methodOn(UserController.class).createUser(null)).withRel("create-user")
        );

        BaseResponse<UserResource> response = BaseResponse.success(
                userResource,
                "User retrieved successfully",
                links
        );

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "\uD83D\uDD0D \uD83D\uDCE7 Поиск пользователя по email",
            description = "Находит пользователя по email адресу"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Пользователь найден",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден"
            )
    })
    @GetMapping("/email/{email}")
    public ResponseEntity<UserResponse> getUserByEmail(@PathVariable String email) {
        UserResponse user = userService.getUserByEmail(email);
        return ResponseEntity.ok(user);
    }

//    @Operation(
//            summary = " \uD83D\uDC4B Создать нового пользователя",
//            description = "Создает нового пользователя в системе"
//    )
//    @ApiResponses(value = {
//            @ApiResponse(
//                    responseCode = "200",
//                    description = "Пользователь успешно создан",
//                    content = @Content(schema = @Schema(implementation = UserResponse.class))
//            ),
//            @ApiResponse(
//                    responseCode = "400",
//                    description = "Неверные параметры запроса или пользователь уже существует"
//            ),
//            @ApiResponse(
//                    responseCode = "500",
//                    description = "Внутренняя ошибка сервера"
//            )
//    })
//    @PostMapping
//    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest userRequest) {
//        UserResponse createdUser = userService.createUser(userRequest);
//
//        UserResponse userResponse = userService.createUser(userRequest);
//        UserResource userResource = convertToResource(userResponse);
//
//        // HATEOAS ссылки
//        List<Link> links = List.of(
//                linkTo(methodOn(UserController.class).createUser(null)).withSelfRel(),
//                linkTo(methodOn(UserController.class).getUserById(userResource.getId())).withRel("self"),
//                linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users"),
//                linkTo(methodOn(UserController.class).updateUser(userResource.getId(), null)).withRel("update"),
//                linkTo(methodOn(UserController.class).deleteUser(userResource.getId())).withRel("delete"),
//                linkTo(methodOn(UserController.class).getUserByEmail(userResource.getEmail())).withRel("by-email")
////                linkTo(methodOn(EmailController.class).getRoot()).withRel("email-service"),
////                linkTo(methodOn(TestController.class).getRoot()).withRel("test-endpoints")
//        );
//
//        BaseResponse<UserResource> response = BaseResponse.success(
//                userResource,
//                "User created successfully",
//                links
//        );
//        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
//    }

    @Operation(
            summary = "⭐Создать нового пользователя",
            description = "Создает нового пользователя в системе. Возвращает HATEOAS ссылки для навигации."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Пользователь успешно создан",
                    content = @Content(schema = @Schema(implementation = BaseResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверные параметры запроса или пользователь уже существует"
            )
    })
    @PostMapping
    public ResponseEntity<BaseResponse<UserResource>> createUser(
            @Parameter(description = "Данные нового пользователя", required = true)
            @Valid @RequestBody UserRequest userRequest) {

        UserResponse userResponse = userService.createUser(userRequest);
        UserResource userResource = convertToResource(userResponse);

        // HATEOAS ссылки
        List<Link> links = List.of(
                linkTo(methodOn(UserController.class).createUser(null)).withSelfRel(),
                linkTo(methodOn(UserController.class).getUserById(userResource.getId())).withRel("self"),
                linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users"),
                linkTo(methodOn(UserController.class).updateUser(userResource.getId(), null)).withRel("update"),
                linkTo(methodOn(UserController.class).deleteUser(userResource.getId())).withRel("delete"),
                linkTo(methodOn(UserController.class).getUserByEmail(userResource.getEmail())).withRel("by-email")
//                linkTo(methodOn(EmailController.class).getRoot()).withRel("email-service"),
//                linkTo(methodOn(TestController.class).getRoot()).withRel("test-endpoints")
        );

        BaseResponse<UserResource> response = BaseResponse.success(
                userResource,
                "User created successfully",
                links
        );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "\uD83D\uDD04Обновить пользователя",
            description = "Обновляет информацию о существующем пользователе"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Пользователь успешно обновлен",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден"
            )
    })
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest userRequest) {
        UserResponse updatedUser = userService.updateUser(id, userRequest);
        return ResponseEntity.ok(updatedUser);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "❌Удалить пользователя",
            description = "Удаляет пользователя из системы по его идентификатору"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Пользователь успешно удален"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден"
            )
    })
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    @Operation(summary = "\uD83E\uDDEEПолучить количество пользователей в системе")
    public ResponseEntity<Long> getUserCount() {
        long count = userService.getUserCount();
        return ResponseEntity.ok(count);
    }

    @Operation(
            summary = "Корневой endpoint пользователей",
            description = "Возвращает все доступные endpoints для управления пользователями с HATEOAS ссылками"
    )
    @ApiResponse(responseCode = "200", description = "Доступные endpoints")
    @GetMapping("/")
    public ResponseEntity<BaseResponse<Void>> getRoot() {
        List<Link> links = List.of(
                linkTo(methodOn(UserController.class).getRoot()).withSelfRel(),
                linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users"),
                linkTo(methodOn(UserController.class).createUser(null)).withRel("create-user")
//                linkTo(methodOn(EmailController.class).getRoot()).withRel("email-service"),
//                linkTo(methodOn(TestController.class).getRoot()).withRel("test-endpoints")
        );

        BaseResponse<Void> response = BaseResponse.success(
                null,
                "User Management API endpoints",
                links
        );

        return ResponseEntity.ok(response);
    }

    // Вспомогательный метод для конвертации UserResponse в UserResource
    private UserResource convertToResource(UserResponse userResponse) {
        UserResource resource = new UserResource(
                userResponse.getId(),
                userResponse.getName(),
                userResponse.getEmail(),
                userResponse.getCreatedAt(),
                userResponse.getUpdatedAt()
        );

        // Добавляем базовые ссылки для ресурса
        resource.add(
                linkTo(methodOn(UserController.class).getUserById(userResponse.getId())).withSelfRel(),
                linkTo(methodOn(UserController.class).updateUser(userResponse.getId(), null)).withRel("update"),
                linkTo(methodOn(UserController.class).deleteUser(userResponse.getId())).withRel("delete")
        );

        return resource;
    }

//
//    @GetMapping("/health")
//    public String health() {
//        return "User Service is UP! 🟢";
//    }

    @GetMapping("/info")
    public String info() {
        return "User Service - Eureka Client 📍";
    }

    // Health check endpoint для тестирования
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("User Service with Circuit Breaker is UP! 🟢⚡");
    }

    // Endpoint для тестирования Circuit Breaker
    @GetMapping("/test-circuit-breaker/{id}")
    public ResponseEntity<UserResponse> testCircuitBreaker(@PathVariable Long id) {
        //logger.info("🧪 Тестирование Circuit Breaker с ID: {}", id);

        // ID 999 будет вызывать fallback для демонстрации
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }
}