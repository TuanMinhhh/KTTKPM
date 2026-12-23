package com.laundry.common.web;

import com.laundry.common.AccessDeniedException;
import com.laundry.common.BusinessException;
import com.laundry.common.NotFoundException;
import com.laundry.common.RemoteServiceException;
import com.laundry.common.UnauthenticatedException;
import com.laundry.common.feign.FeignSupportConfig;
import feign.FeignException;
import feign.RetryableException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Chuyển ngoại lệ thành phản hồi JSON (ApiError) với mã HTTP phù hợp. */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> notFound(NotFoundException e, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, e.getMessage(), req);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> business(BusinessException e, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, e.getMessage(), req);
    }

    @ExceptionHandler(UnauthenticatedException.class)
    public ResponseEntity<ApiError> unauthenticated(UnauthenticatedException e, HttpServletRequest req) {
        return build(HttpStatus.UNAUTHORIZED, e.getMessage(), req);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> denied(AccessDeniedException e, HttpServletRequest req) {
        return build(HttpStatus.FORBIDDEN, e.getMessage(), req);
    }

    /** Lỗi trả về từ service khác: giữ nguyên mã và thông điệp; lỗi 5xx đổi thành 503. */
    @ExceptionHandler(RemoteServiceException.class)
    public ResponseEntity<ApiError> remote(RemoteServiceException e, HttpServletRequest req) {
        HttpStatus status = HttpStatus.resolve(e.status());
        if (status == null || status.is5xxServerError()) {
            status = HttpStatus.SERVICE_UNAVAILABLE;
        }
        return build(status, e.getMessage(), req);
    }

    /** Không kết nối được tới service khác (service đang tắt). */
    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<ApiError> unreachable(RetryableException e, HttpServletRequest req) {
        String target = e.request() != null ? FeignSupportConfig.serviceName(e.request()) : "service phụ thuộc";
        return build(HttpStatus.SERVICE_UNAVAILABLE,
            "Không kết nối được tới " + target + ". Vui lòng thử lại sau.", req);
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ApiError> feign(FeignException e, HttpServletRequest req) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, "Service phụ thuộc đang gặp sự cố.", req);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
        MissingServletRequestParameterException.class, IllegalArgumentException.class})
    public ResponseEntity<ApiError> badRequest(Exception e, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "Dữ liệu gửi lên không hợp lệ.", req);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> noResource(NoResourceFoundException e, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "Không tìm thấy API được yêu cầu.", req);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> methodNotAllowed(HttpRequestMethodNotSupportedException e, HttpServletRequest req) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, "API không hỗ trợ phương thức " + e.getMethod() + ".", req);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> mediaType(HttpMediaTypeNotSupportedException e, HttpServletRequest req) {
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Dữ liệu phải gửi dạng JSON.", req);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> other(Exception e, HttpServletRequest req) {
        log.error("Lỗi không mong đợi", e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi hệ thống, vui lòng thử lại.", req);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String message, HttpServletRequest req) {
        return ResponseEntity.status(status)
            .body(new ApiError(status.value(), status.getReasonPhrase(), message, req.getRequestURI(), LocalDateTime.now()));
    }
}
