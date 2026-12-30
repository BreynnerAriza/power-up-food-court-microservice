package com.pragma.powerup.infrastructure.exceptionhandler;

import com.pragma.powerup.domain.constants.DishConstants;
import com.pragma.powerup.domain.constants.RestaurantConstants;
import com.pragma.powerup.domain.exception.DomainErrorCode;
import com.pragma.powerup.domain.exception.InvalidDataException;
import com.pragma.powerup.domain.exception.ResourceAlreadyExistsException;
import com.pragma.powerup.domain.exception.ResourceNotFoundException;
import com.pragma.powerup.infrastructure.out.gateway.exception.ExternalServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ControllerAdvisorTest {

    private ControllerAdvisor controllerAdvisor;

    @BeforeEach
    void setUp() {
        controllerAdvisor = new ControllerAdvisor();
    }

    @Test
    @DisplayName("Should return 404 problem detail with domain code when ResourceNotFoundException is thrown")
    void handleResourceNotFoundException_ShouldReturn404_WhenExceptionIsThrown() {
        String message = String.format(DishConstants.ErrorMessages.CATEGORY_NOT_FOUND, 99L);
        ResourceNotFoundException exception = new ResourceNotFoundException(
                DomainErrorCode.CATEGORY_NOT_FOUND,
                message
        );

        ResponseEntity<ProblemDetail> response = controllerAdvisor.handleResourceNotFoundException(exception);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
        assertEquals(ExceptionResponse.NO_DATA_FOUND.getTitle(), response.getBody().getTitle());
        assertEquals(ExceptionResponse.NO_DATA_FOUND.getTypeUri(), response.getBody().getType());
        assertEquals(message, response.getBody().getDetail());
        assertNotNull(response.getBody().getProperties());
        assertEquals(DomainErrorCode.CATEGORY_NOT_FOUND.name(), response.getBody().getProperties().get("code"));
        assertNotNull(response.getBody().getProperties().get("timestamp"));
    }

    @Test
    @DisplayName("Should return 409 problem detail with domain code when ResourceAlreadyExistsException is thrown")
    void handleResourceAlreadyExistsException_ShouldReturn409_WhenExceptionIsThrown() {
        String message = String.format(RestaurantConstants.ErrorMessages.NIT_ALREADY_EXISTS, "900123456");
        ResourceAlreadyExistsException exception = new ResourceAlreadyExistsException(
                DomainErrorCode.RESTAURANT_NIT_ALREADY_EXISTS,
                message
        );

        ResponseEntity<ProblemDetail> response = controllerAdvisor.handleResourceAlreadyExistsException(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.CONFLICT.value(), response.getBody().getStatus());
        assertEquals(ExceptionResponse.RESOURCE_ALREADY_EXISTS.getTitle(), response.getBody().getTitle());
        assertEquals(ExceptionResponse.RESOURCE_ALREADY_EXISTS.getTypeUri(), response.getBody().getType());
        assertEquals(message, response.getBody().getDetail());
        assertNotNull(response.getBody().getProperties());
        assertEquals(DomainErrorCode.RESTAURANT_NIT_ALREADY_EXISTS.name(), response.getBody().getProperties().get("code"));
        assertNotNull(response.getBody().getProperties().get("timestamp"));
    }

    @Test
    @DisplayName("Should return 400 problem detail with domain code when InvalidDataException is thrown")
    void handleInvalidDataException_ShouldReturn400_WhenExceptionIsThrown() {
        String message = String.format(RestaurantConstants.ErrorMessages.OWNER_NOT_VALID, 2L);
        InvalidDataException exception = new InvalidDataException(DomainErrorCode.OWNER_ROLE_INVALID, message);

        ResponseEntity<ProblemDetail> response = controllerAdvisor.handleInvalidDataException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertEquals(ExceptionResponse.INVALID_DATA.getTitle(), response.getBody().getTitle());
        assertEquals(ExceptionResponse.INVALID_DATA.getTypeUri(), response.getBody().getType());
        assertEquals(message, response.getBody().getDetail());
        assertNotNull(response.getBody().getProperties());
        assertEquals(DomainErrorCode.OWNER_ROLE_INVALID.name(), response.getBody().getProperties().get("code"));
        assertNotNull(response.getBody().getProperties().get("timestamp"));
    }

    @Test
    @DisplayName("Should return 400 problem detail with joined field errors when MethodArgumentNotValidException is thrown")
    void handleMethodArgumentNotValidException_ShouldReturn400_WhenFieldErrorsExist() {
        BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "createRestaurantRequestDto");
        bindingResult.addError(new FieldError("createRestaurantRequestDto", "name", RestaurantConstants.ErrorMessages.NAME_REQUIRED));
        bindingResult.addError(new FieldError("createRestaurantRequestDto", "nit", RestaurantConstants.ErrorMessages.NIT_INVALID_FORMAT));
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        when(exception.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<ProblemDetail> response = controllerAdvisor.handleMethodArgumentNotValidException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertEquals(ExceptionResponse.VALIDATION_ERROR.getTitle(), response.getBody().getTitle());
        assertEquals(ExceptionResponse.VALIDATION_ERROR.getTypeUri(), response.getBody().getType());
        assertEquals(
                RestaurantConstants.ErrorMessages.NAME_REQUIRED + ", " + RestaurantConstants.ErrorMessages.NIT_INVALID_FORMAT,
                response.getBody().getDetail()
        );
        assertNotNull(response.getBody().getProperties());
        assertEquals(ExceptionResponse.VALIDATION_ERROR.name(), response.getBody().getProperties().get("code"));
        assertNotNull(response.getBody().getProperties().get("timestamp"));
    }

    @ParameterizedTest
    @CsvSource({
            "NO_DATA_FOUND, 404",
            "EXTERNAL_SERVICE_TIMEOUT, 504",
            "EXTERNAL_SERVICE_UNAVAILABLE, 503",
            "EXTERNAL_SERVICE_RATE_LIMITED, 503",
            "EXTERNAL_SERVICE_AUTHENTICATION_FAILURE, 502",
            "EXTERNAL_SERVICE_ACCESS_DENIED, 502",
            "EXTERNAL_SERVICE_INVALID_RESPONSE, 502",
            "EXTERNAL_SERVICE_REQUEST_REJECTED, 502"
    })
    @DisplayName("Should return problem detail using the ExceptionResponse carried by ExternalServiceException")
    void handleExternalServiceException_ShouldReturnMappedStatus_WhenErrorIsThrown(
            ExceptionResponse expectedResponse,
            int expectedStatus
    ) {
        String message = "User service request failed.";
        ExternalServiceException exception = new ExternalServiceException("User service", expectedResponse, message);

        ResponseEntity<ProblemDetail> response = controllerAdvisor.handleExternalServiceException(exception);

        assertEquals(HttpStatus.valueOf(expectedStatus), response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedStatus, response.getBody().getStatus());
        assertEquals(expectedResponse.getTitle(), response.getBody().getTitle());
        assertEquals(expectedResponse.getTypeUri(), response.getBody().getType());
        assertEquals(message, response.getBody().getDetail());
        assertNotNull(response.getBody().getProperties());
        assertEquals(expectedResponse.name(), response.getBody().getProperties().get("code"));
        assertNotNull(response.getBody().getProperties().get("timestamp"));
    }

    @Test
    @DisplayName("Should use custom errorCode from ExternalServiceException when provided")
    void handleExternalServiceException_ShouldUseCustomErrorCode_WhenProvided() {
        String message = String.format(RestaurantConstants.ErrorMessages.OWNER_NOT_FOUND, 99L);
        ExternalServiceException exception = new ExternalServiceException(
                "User service",
                ExceptionResponse.NO_DATA_FOUND,
                DomainErrorCode.OWNER_NOT_FOUND.name(),
                message,
                null
        );

        ResponseEntity<ProblemDetail> response = controllerAdvisor.handleExternalServiceException(exception);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(message, response.getBody().getDetail());
        assertNotNull(response.getBody().getProperties());
        assertEquals(DomainErrorCode.OWNER_NOT_FOUND.name(), response.getBody().getProperties().get("code"));
    }

    @Test
    @DisplayName("Should return 400 problem detail when HttpMessageNotReadableException is thrown")
    void handleHttpMessageNotReadableException_ShouldReturn400_WhenJsonIsMalformed() {
        HttpMessageNotReadableException exception = mock(HttpMessageNotReadableException.class);

        ResponseEntity<ProblemDetail> response = controllerAdvisor.handleHttpMessageNotReadableException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertEquals(ExceptionResponse.MALFORMED_JSON.getTitle(), response.getBody().getTitle());
        assertEquals(ExceptionResponse.MALFORMED_JSON.getTypeUri(), response.getBody().getType());
        assertEquals(
                "The request body is invalid or does not have a properly structured JSON format.",
                response.getBody().getDetail()
        );
        assertNotNull(response.getBody().getProperties());
        assertEquals(ExceptionResponse.MALFORMED_JSON.name(), response.getBody().getProperties().get("code"));
        assertNotNull(response.getBody().getProperties().get("timestamp"));
    }

}
