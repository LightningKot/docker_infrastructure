package com.example.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Запрос для создания или обновления пользователя")
public class UserRequest {

    @Schema(description = "Полное имя пользователя", example = "John Doe")
    @NotBlank(message = "Имя является обязательным")
    @Size(min = 2, max = 100, message = "Имя должно быть не меньше 2 и не больше 100 символлов")
    private String name;

    @Schema(description = "Почта пользователя", example = "john.doe@example.com", pattern = "^[A-Za-z0-9+_.-]+@(.+)$")
    @Email(message = "Почта дб корректна")
    @NotBlank(message = "Почта обязательна")
    private String email;

    @Schema(description = "Возраст пользователя", example = "30")
    @Min(value = 0, message = "Возраст дб полодителен")
    @Max(value = 150, message = "Возраст < 150")
    private Integer age;

    // Constructors
    public UserRequest() {}

    public UserRequest(String name, String email, Integer age) {
        this.name = name;
        this.email = email;
        this.age = age;
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
}