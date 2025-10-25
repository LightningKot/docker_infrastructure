package com.example.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.RepresentationModel;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Базовый ответ с HATEOAS ссылками")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BaseResponse<T> extends RepresentationModel<BaseResponse<T>> {

    @Schema(description = "Данные ответа")
    private T data;

    @Schema(description = "Сообщение")
    private String message;

    @Schema(description = "Временная метка")
    private LocalDateTime timestamp;

    @Schema(description = "Статус операции")
    private boolean success;

    public BaseResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public BaseResponse(T data, String message, boolean success) {
        this();
        this.data = data;
        this.message = message;
        this.success = success;
    }

    public BaseResponse(T data, String message, boolean success, List<Link> links) {
        this(data, message, success);
        if (links != null) {
            this.add(links);
        }
    }

    // Статические методы-конструкторы
    public static <T> BaseResponse<T> success(T data, String message) {
        return new BaseResponse<>(data, message, true);
    }

    public static <T> BaseResponse<T> success(T data, String message, List<Link> links) {
        return new BaseResponse<>(data, message, true, links);
    }

    public static <T> BaseResponse<T> error(String message) {
        return new BaseResponse<>(null, message, false);
    }

    public static <T> BaseResponse<T> error(String message, List<Link> links) {
        return new BaseResponse<>(null, message, false, links);
    }

    // Геттеры и сеттеры
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
}