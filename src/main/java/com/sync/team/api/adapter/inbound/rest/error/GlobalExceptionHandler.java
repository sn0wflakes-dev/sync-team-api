package com.sync.team.api.adapter.inbound.rest.error;

import com.sync.team.api.adapter.inbound.rest.model.WebResponse;
import com.sync.team.api.core.exception.DomainException;
import com.sync.team.api.core.exception.user.EmailAlreadyExist;
import com.sync.team.api.core.exception.user.UsernameAlreadyExist;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LogManager.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<WebResponse<String>> validationEx(ConstraintViolationException ex, HttpServletRequest http) {
        List<Map<String, String>> violationList = ex.getConstraintViolations().stream()
                .map(constraintViolation -> {
                    Map<String, String> errorList = new HashMap<>();
                    errorList.put("Field", constraintViolation.getPropertyPath().toString());
                    errorList.put("Message", constraintViolation.getMessage());
                    return errorList;
                }).toList();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(WebResponse.<String>builder()
                        .metadata(WebResponse.Metadata.builder()
                                .requestId(UUID.randomUUID().toString())
                                .timestamp(OffsetDateTime.now().toString())
                                .path(http.getRequestURI())
                                .build())
                        .errors(WebResponse.Errors.builder()
                                .errorCode("VALIDATION_ERROR")
                                .message("Validation error")
                                .detail(violationList)
                                .build())
                        .build());

    }


    @ExceptionHandler({UsernameAlreadyExist.class, EmailAlreadyExist.class})
    public ResponseEntity<WebResponse<String>> handleUserConflictExceptions(DomainException ex, HttpServletRequest http) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(WebResponse.<String>builder()
                        .metadata(WebResponse.Metadata.builder()
                                .requestId(UUID.randomUUID().toString())
                                .timestamp(OffsetDateTime.now().toString())
                                .path(http.getRequestURI())
                                .build())
                        .errors(WebResponse.Errors.builder()
                                .errorCode(ex.getCode())
                                .message(ex.getMessage())
                                .build())
                        .build());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<WebResponse<String>> handleGenericException(Exception ex, HttpServletRequest http) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(WebResponse.<String>builder()
                        .metadata(WebResponse.Metadata.builder()
                                .requestId(UUID.randomUUID().toString())
                                .timestamp(OffsetDateTime.now().toString())
                                .path(http.getRequestURI())
                                .build())
                        .errors(WebResponse.Errors.builder()
                                .errorCode("Internal Server Error")
                                .message(ex.getMessage())
                                .build())
                        .build());
    }
}