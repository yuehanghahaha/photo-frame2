package com.renjian.liuyingpu.common;

public record ApiResponse<T>(
        boolean success,
        String code,
        String message,
        String traceId,
        T data,
        Object details
) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, ErrorCode.OK.code(), ErrorCode.OK.message(), TraceIds.current(), data, null);
    }

    public static ApiResponse<Void> fail(ErrorCode errorCode, Object details) {
        return new ApiResponse<>(false, errorCode.code(), errorCode.message(), TraceIds.current(), null, details);
    }
}
