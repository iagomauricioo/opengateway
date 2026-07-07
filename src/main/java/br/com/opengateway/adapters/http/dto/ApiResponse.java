package br.com.opengateway.adapters.http.dto;

public record ApiResponse<T>(
    T data,
    boolean success,
    String error
) {
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(data, true, null);
    }

    public static <T> ApiResponse<T> failure(String error) {
        return new ApiResponse<>(null, false, error);
    }
}
