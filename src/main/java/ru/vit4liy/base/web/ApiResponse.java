package ru.vit4liy.base.web;

public class ApiResponse<T> {
    public int status;
    public T data;
    public String error;

    public ApiResponse() {
    }

    public ApiResponse(int status, T data, String error) {
        this.status = status;
        this.data = data;
        this.error = error;
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(1, data, null);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(0, null, message);
    }
}