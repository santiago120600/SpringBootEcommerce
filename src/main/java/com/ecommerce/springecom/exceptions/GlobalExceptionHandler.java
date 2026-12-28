package com.ecommerce.springecom.exceptions;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ecommerce.springecom.payload.APIResponse;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.InvalidFormatException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException e) {
        Map<String, String> response = new HashMap<>();
        e.getBindingResult().getAllErrors().forEach(err -> {
            String fieldName = ((FieldError) err).getField();
            String message = err.getDefaultMessage();
            response.put(fieldName, message);
        });
        return new ResponseEntity<>(response, e.getStatusCode());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDataIntegrityViolationException(
            DataIntegrityViolationException e) {
        Map<String, String> response = new HashMap<>();
        String causeMessage = e.getMostSpecificCause().getMessage();
        Matcher columnMatcher = causeMessage == null
                ? null
                : Pattern.compile("ON\\s+[^()]+\\(\\s*([\\w]+)", Pattern.CASE_INSENSITIVE)
                        .matcher(causeMessage);

        if (columnMatcher != null && columnMatcher.find()) {
            String fieldName = columnMatcher.group(1).toLowerCase(Locale.ROOT);
            String[] nameParts = fieldName.split("_");
            StringBuilder propertyName = new StringBuilder(nameParts[0]);
            for (int i = 1; i < nameParts.length; i++) {
                propertyName.append(Character.toUpperCase(nameParts[i].charAt(0)))
                        .append(nameParts[i].substring(1));
            }
            fieldName = propertyName.toString();
            response.put(fieldName, "A value for " + fieldName + " already exists");
        } else {
            response.put("error", "A data integrity constraint was violated");
        }
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<APIResponse> handleResourceNotFoundException(ResourceNotFoundException e){
        APIResponse apiResponse = new APIResponse(e.getMessage(), false);
        return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(APIException.class)
    public ResponseEntity<APIResponse> handleAPIException(APIException e){
        APIResponse apiResponse = new APIResponse(e.getMessage(), false);
        return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<APIResponse> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        Throwable cause = e.getCause();
        while (cause != null && !(cause instanceof InvalidFormatException)) {
            cause = cause.getCause();
        }

        String message = "Invalid request body";
        if (cause instanceof InvalidFormatException invalidFormat) {
            String field = extractFieldName(invalidFormat.getPath());
            Class<?> targetType = invalidFormat.getTargetType();
            if (targetType != null && targetType.isEnum()) {
                String allowedValues = Arrays.stream(targetType.getEnumConstants())
                        .map(Object::toString)
                        .collect(Collectors.joining(", "));
                message = String.format("Invalid value '%s' provided for %s. Allowed values: %s",
                        invalidFormat.getValue(), field, allowedValues);
            } else {
                message = String.format("Invalid value '%s' provided for %s",
                        invalidFormat.getValue(), field != null ? field : "request");
            }
        }
        return new ResponseEntity<>(new APIResponse(message, false), HttpStatus.BAD_REQUEST);
    }

    private String extractFieldName(List<JacksonException.Reference> path) {
        if (path == null) {
            return null;
        }
        for (int i = path.size() - 1; i >= 0; i--) {
            String propertyName = path.get(i).getPropertyName();
            if (propertyName != null && !propertyName.isBlank()) {
                return propertyName;
            }
        }
        return null;
    }

}
