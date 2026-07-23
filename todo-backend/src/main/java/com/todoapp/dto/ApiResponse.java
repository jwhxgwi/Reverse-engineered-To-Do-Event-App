package com.todoapp.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private int code;
    private String message;

    private T data;

    private Long total;

    @JsonProperty("deleted_count")
    private Integer deletedCount;

    private String detail;

    public static <T> ApiResponse<T> success(int code, String message, T data) {
        return ApiResponse.<T>builder()
                .code(code)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> success(int code, String message, T data, Long total) {
        return ApiResponse.<T>builder()
                .code(code)
                .message(message)
                .data(data)
                .total(total)
                .build();
    }

    public static <T> ApiResponse<T> success(int code, String message, Integer deletedCount) {
        return ApiResponse.<T>builder()
                .code(code)
                .message(message)
                .deletedCount(deletedCount)
                .build();
    }

    public static <T> ApiResponse<T> error(int code, String message, String detail) {
        return ApiResponse.<T>builder()
                .code(code)
                .message(message)
                .detail(detail)
                .build();
    }
}
