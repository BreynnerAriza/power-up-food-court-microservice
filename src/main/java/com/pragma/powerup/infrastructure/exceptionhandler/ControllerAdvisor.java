package com.pragma.powerup.infrastructure.exceptionhandler;

import com.pragma.powerup.domain.exception.InvalidDataException;
import com.pragma.powerup.domain.exception.ResourceAlreadyExistsException;
import com.pragma.powerup.domain.exception.ResourceNotFoundException;
import com.pragma.powerup.infrastructure.out.gateway.exception.ExternalServiceException;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ControllerAdvisor {

    private static final String CODE_PROPERTY = "code";
    private static final String TIMESTAMP_PROPERTY = "timestamp";
    private static final String MALFORMED_JSON_MESSAGE = "The request body is invalid or does not have a properly structured JSON format.";

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleResourceNotFoundException(ResourceNotFoundException ex) {
        return buildResponse(ex.getMessage(), ExceptionResponse.NO_DATA_FOUND, ex.getCode().name());
    }

    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<ProblemDetail> handleResourceAlreadyExistsException(ResourceAlreadyExistsException ex) {
        return buildResponse(ex.getMessage(), ExceptionResponse.RESOURCE_ALREADY_EXISTS, ex.getCode().name());
    }

    @ExceptionHandler(InvalidDataException.class)
    public ResponseEntity<ProblemDetail> handleInvalidDataException(InvalidDataException ex) {
        return buildResponse(ex.getMessage(), ExceptionResponse.INVALID_DATA, ex.getCode().name());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        return buildResponse(detail, ExceptionResponse.VALIDATION_ERROR);
    }

    @ExceptionHandler(ExternalServiceException.class)
    public ResponseEntity<ProblemDetail> handleExternalServiceException(ExternalServiceException ex) {
        String code = ex.getErrorCode() != null ? ex.getErrorCode() : ex.getResponse().name();
        return buildResponse(ex.getMessage(), ex.getResponse(), code);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        return buildResponse(MALFORMED_JSON_MESSAGE, ExceptionResponse.MALFORMED_JSON);
    }

    private ResponseEntity<ProblemDetail> buildResponse(
            String detail,
            ExceptionResponse exceptionResponse
    ) {
        return buildResponse(detail, exceptionResponse, exceptionResponse.name());
    }

    private ResponseEntity<ProblemDetail> buildResponse(
            String detail,
            ExceptionResponse exceptionResponse,
            String code
    ) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(exceptionResponse.getStatus(), detail);
        problemDetail.setTitle(exceptionResponse.getTitle());
        problemDetail.setType(exceptionResponse.getTypeUri());
        problemDetail.setProperty(CODE_PROPERTY, code);
        problemDetail.setProperty(TIMESTAMP_PROPERTY, Instant.now());
        return new ResponseEntity<>(problemDetail, exceptionResponse.getStatus());
    }

}
