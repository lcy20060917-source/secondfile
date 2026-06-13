package com.md.baseplatform.common;

/**
 * 统一 API 响应体，包含成功标识、消息和数据。
 */
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;

    /** 构建成功响应 */
    public static <T> ApiResponse<T> ok(T data) {
        ApiResponse<T> response = new ApiResponse<T>();
        response.success = true;
        response.message = "OK";
        response.data = data;
        return response;
    }

    /** 构建失败响应 */
    public static <T> ApiResponse<T> fail(String message) {
        ApiResponse<T> response = new ApiResponse<T>();
        response.success = false;
        response.message = message;
        return response;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public T getData() { return data; }
}
