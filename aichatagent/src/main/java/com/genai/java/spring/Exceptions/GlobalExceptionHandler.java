package com.genai.java.spring.Exceptions;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

// created below class to get a clean exception response reason
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(IllegalArgumentException ex) {
        Map<String, String> errorResponse = new LinkedHashMap<>();
        errorResponse.put("code", "bad request");
        errorResponse.put("message", ex.getMessage());
        return ResponseEntity.ok(errorResponse);
    }
}

