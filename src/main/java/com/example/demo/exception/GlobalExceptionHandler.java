package com.example.demo.exception;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.demo.enums.RequestStatus;
import com.example.demo.model.dto.ErrorResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        // Convert to a list of ValidationError objects
        List<ValidationError> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> ValidationError.builder()
                        .field(error.getField())
                        .message(error.getDefaultMessage())
                        .build())
                .collect(Collectors.toList());

        // Build and return the error response
        ErrorResponse rs = ErrorResponse.builder()
                .status(RequestStatus.VALIDATE)
                .validationErrors(errors)
                .build();
        return new ResponseEntity<>(rs, HttpStatus.OK);
    }

    @ExceptionHandler(ActionException.class)
    public ResponseEntity<ErrorResponse> handleActionException(ActionException ex) {

        log.error("Error from action exception handler: ", ex);

        // Create a generic error response
        ErrorResponse rs = ErrorResponse.builder()
                .status(RequestStatus.FAIL)
                .message(String.format("[%s] %s", ex.getErrorCode(), ex.getMessage()))
                .build();

        return new ResponseEntity<>(rs, HttpStatus.OK);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(Exception ex) {

        log.error("Error from global exception handler: ", ex);

        // Create a generic error response
        ErrorResponse rs = ErrorResponse.builder()
                .status(RequestStatus.FAIL)
                .message("很抱歉，目前系統忙碌中，請稍後再試...")
                .build();

        return new ResponseEntity<>(rs, HttpStatus.OK);
    }
}
