package com.ecommerce.springecom.exceptions;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ecommerce.springecom.payload.APIResponse;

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

}
