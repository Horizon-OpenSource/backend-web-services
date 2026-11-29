package com.horizon.ecotrack.platform.carbonfootprint.interfaces.rest;

import com.horizon.ecotrack.platform.carbonfootprint.application.CalculationIncompleteException;
import com.horizon.ecotrack.platform.carbonfootprint.application.ResourceConflictException;
import com.horizon.ecotrack.platform.carbonfootprint.application.ResourceNotFoundException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(basePackages = "com.horizon.ecotrack.platform.carbonfootprint.interfaces.rest")
public class CarbonFootprintExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> notFound(ResourceNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ResourceConflictException.class)
    public ResponseEntity<Map<String, String>> conflict(ResourceConflictException ex) {
        return error(HttpStatus.CONFLICT, ex.getMessage());
    }

    /** 422 with every item that prevents the calculation (US-34). */
    @ExceptionHandler(CalculationIncompleteException.class)
    public ResponseEntity<Map<String, Object>> incomplete(CalculationIncompleteException ex) {
        var pending = ex.getPending().stream().map(issue -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("reason", issue.reason().name());
            if (issue.activityDataId() != null) item.put("activityDataId", issue.activityDataId());
            if (issue.sourceName() != null) item.put("sourceName", issue.sourceName());
            return item;
        }).toList();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "Unprocessable Content");
        body.put("message", ex.getMessage());
        body.put("period", ex.getPeriod());
        body.put("pending", pending);
        return ResponseEntity.status(422).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> invalidFields(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(field -> field.getField() + ": " + field.getDefaultMessage())
                .distinct().sorted().collect(Collectors.joining("; "));
        return error(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> invalidDomain(IllegalArgumentException ex) {
        return error(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, String>> missingParameter(MissingServletRequestParameterException ex) {
        return error(HttpStatus.BAD_REQUEST, ex.getParameterName() + " is required");
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Map<String, String>> invalidRequest() {
        return error(HttpStatus.BAD_REQUEST, "Invalid request body or parameter");
    }

    private ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", status.getReasonPhrase(), "message", message));
    }
}