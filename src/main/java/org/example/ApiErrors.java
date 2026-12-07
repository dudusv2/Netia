package org.example;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.UUID;

@RestControllerAdvice
class ApiErrors {
    @ExceptionHandler(ApiException.class) ResponseEntity<ApiError> api(ApiException e,HttpServletRequest request) {
        HttpStatus status=e.code.equals("TROUBLE_TICKET_NOT_FOUND")?HttpStatus.NOT_FOUND:HttpStatus.FORBIDDEN;
        return ResponseEntity.status(status).body(new ApiError(e.code,e.getMessage(),requestId()));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ApiError> invalid(MethodArgumentNotValidException e,HttpServletRequest request) {
        return ResponseEntity.badRequest().body(new ApiError("VALIDATION_ERROR","Żądanie nie spełnia wymagań kontraktu API.",requestId()));
    }
    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class) ResponseEntity<ApiError> malformed(Exception e,HttpServletRequest request) {
        return ResponseEntity.badRequest().body(new ApiError("VALIDATION_ERROR","Niepoprawny format żądania.",requestId()));
    }
    private String requestId() { return UUID.randomUUID().toString(); }
}
