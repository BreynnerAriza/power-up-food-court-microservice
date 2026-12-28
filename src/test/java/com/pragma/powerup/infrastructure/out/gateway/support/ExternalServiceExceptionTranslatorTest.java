package com.pragma.powerup.infrastructure.out.gateway.support;

import com.pragma.powerup.infrastructure.exceptionhandler.ExceptionResponse;
import com.pragma.powerup.infrastructure.out.gateway.exception.ExternalServiceException;
import com.pragma.powerup.infrastructure.out.gateway.support.ExternalServiceExceptionTranslator.MappedError;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExternalServiceExceptionTranslatorTest {

    private static final String SERVICE_NAME = "User service";

    @Test
    @DisplayName("Should return action result when external call succeeds")
    void execute_ShouldReturnResult_WhenActionSucceeds() {
        Boolean result = ExternalServiceExceptionTranslator.execute(SERVICE_NAME, () -> Boolean.TRUE);

        assertEquals(Boolean.TRUE, result);
    }

    @ParameterizedTest
    @CsvSource({
            "401, EXTERNAL_SERVICE_AUTHENTICATION_FAILURE",
            "403, EXTERNAL_SERVICE_ACCESS_DENIED",
            "404, EXTERNAL_SERVICE_REQUEST_REJECTED",
            "408, EXTERNAL_SERVICE_TIMEOUT",
            "429, EXTERNAL_SERVICE_RATE_LIMITED",
            "400, EXTERNAL_SERVICE_REQUEST_REJECTED",
            "500, EXTERNAL_SERVICE_UNAVAILABLE",
            "502, EXTERNAL_SERVICE_UNAVAILABLE",
            "503, EXTERNAL_SERVICE_UNAVAILABLE",
            "504, EXTERNAL_SERVICE_TIMEOUT",
            "505, EXTERNAL_SERVICE_UNAVAILABLE"
    })
    @DisplayName("Should map HTTP status codes to the expected ExceptionResponse")
    void execute_ShouldTranslateHttpException_WhenRestClientResponseExceptionIsThrown(
            int statusCode,
            ExceptionResponse expectedResponse
    ) {
        RestClientResponseException responseException = new RestClientResponseException(
                "Error",
                statusCode,
                "Error",
                HttpHeaders.EMPTY,
                new byte[0],
                StandardCharsets.UTF_8
        );

        ExternalServiceException exception = assertThrows(
                ExternalServiceException.class,
                () -> ExternalServiceExceptionTranslator.execute(SERVICE_NAME, () -> {
                    throw responseException;
                })
        );

        assertEquals(SERVICE_NAME, exception.getServiceName());
        assertEquals(expectedResponse, exception.getResponse());
        assertNull(exception.getErrorCode());
        assertEquals("User service request failed.", exception.getMessage());
        assertSame(responseException, exception.getCause());
    }

    @Test
    @DisplayName("Should map 404 using configured MappedError when upstream code matches")
    void execute_ShouldMap404WithConfiguredError_WhenUpstreamCodeMatches() {
        String body = "{\"status\":404,\"code\":\"USER_NOT_FOUND\",\"detail\":\"User with id '99' does not exist.\"}";
        RestClientResponseException responseException = new RestClientResponseException(
                "Not Found",
                404,
                "Not Found",
                HttpHeaders.EMPTY,
                body.getBytes(StandardCharsets.UTF_8),
                StandardCharsets.UTF_8
        );
        Map<String, MappedError> mappings = Map.of(
                "USER_NOT_FOUND",
                new MappedError(ExceptionResponse.NO_DATA_FOUND, "OWNER_NOT_FOUND", "Owner with id '99' does not exist.")
        );

        ExternalServiceException exception = assertThrows(
                ExternalServiceException.class,
                () -> ExternalServiceExceptionTranslator.execute(SERVICE_NAME, () -> {
                    throw responseException;
                }, mappings)
        );

        assertEquals(ExceptionResponse.NO_DATA_FOUND, exception.getResponse());
        assertEquals("OWNER_NOT_FOUND", exception.getErrorCode());
        assertEquals("Owner with id '99' does not exist.", exception.getMessage());
        assertSame(responseException, exception.getCause());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "   ",
            "not-json",
            "{\"status\":404,\"error\":\"Not Found\",\"detail\":\"No static resource\"}",
            "{\"code\":\"ROLE_NOT_FOUND\"}",
            "{\"code\":\"   \"}",
            "{\"code\":123}"
    })
    @DisplayName("Should map 404 to EXTERNAL_SERVICE_REQUEST_REJECTED when upstream code is missing or unmapped")
    void execute_ShouldMap404ToRequestRejected_WhenCodeIsMissingOrUnmapped(String body) {
        RestClientResponseException responseException = new RestClientResponseException(
                "Not Found",
                404,
                "Not Found",
                HttpHeaders.EMPTY,
                body.getBytes(StandardCharsets.UTF_8),
                StandardCharsets.UTF_8
        );
        Map<String, MappedError> mappings = Map.of(
                "USER_NOT_FOUND",
                new MappedError(ExceptionResponse.NO_DATA_FOUND, "OWNER_NOT_FOUND", "Owner with id '99' does not exist.")
        );

        ExternalServiceException exception = assertThrows(
                ExternalServiceException.class,
                () -> ExternalServiceExceptionTranslator.execute(SERVICE_NAME, () -> {
                    throw responseException;
                }, mappings)
        );

        assertEquals(ExceptionResponse.EXTERNAL_SERVICE_REQUEST_REJECTED, exception.getResponse());
        assertNull(exception.getErrorCode());
        assertEquals("User service request failed.", exception.getMessage());
    }

    @Test
    @DisplayName("Should translate ResourceAccessException with HttpTimeoutException cause to EXTERNAL_SERVICE_TIMEOUT")
    void execute_ShouldTranslateToTimeout_WhenHttpTimeoutExceptionIsInCauseChain() {
        ResourceAccessException accessException = new ResourceAccessException(
                "Timeout",
                new IOException(new HttpTimeoutException("request timed out"))
        );

        ExternalServiceException exception = assertThrows(
                ExternalServiceException.class,
                () -> ExternalServiceExceptionTranslator.execute(SERVICE_NAME, () -> {
                    throw accessException;
                })
        );

        assertEquals(SERVICE_NAME, exception.getServiceName());
        assertEquals(ExceptionResponse.EXTERNAL_SERVICE_TIMEOUT, exception.getResponse());
        assertEquals("User service request timed out.", exception.getMessage());
        assertSame(accessException, exception.getCause());
    }

    @Test
    @DisplayName("Should translate ResourceAccessException with SocketTimeoutException cause to EXTERNAL_SERVICE_TIMEOUT")
    void execute_ShouldTranslateToTimeout_WhenSocketTimeoutExceptionIsInCauseChain() {
        ResourceAccessException accessException = new ResourceAccessException(
                "Read timed out",
                new SocketTimeoutException("read timed out")
        );

        ExternalServiceException exception = assertThrows(
                ExternalServiceException.class,
                () -> ExternalServiceExceptionTranslator.execute(SERVICE_NAME, () -> {
                    throw accessException;
                })
        );

        assertEquals(SERVICE_NAME, exception.getServiceName());
        assertEquals(ExceptionResponse.EXTERNAL_SERVICE_TIMEOUT, exception.getResponse());
        assertEquals("User service request timed out.", exception.getMessage());
        assertSame(accessException, exception.getCause());
    }

    @Test
    @DisplayName("Should translate non-timeout ResourceAccessException to EXTERNAL_SERVICE_UNAVAILABLE")
    void execute_ShouldTranslateToUnavailable_WhenConnectionFails() {
        ResourceAccessException accessException = new ResourceAccessException(
                "Connection refused",
                new IOException("Connection refused")
        );

        ExternalServiceException exception = assertThrows(
                ExternalServiceException.class,
                () -> ExternalServiceExceptionTranslator.execute(SERVICE_NAME, () -> {
                    throw accessException;
                })
        );

        assertEquals(SERVICE_NAME, exception.getServiceName());
        assertEquals(ExceptionResponse.EXTERNAL_SERVICE_UNAVAILABLE, exception.getResponse());
        assertEquals("Unable to communicate with user service.", exception.getMessage());
        assertSame(accessException, exception.getCause());
    }

    @Test
    @DisplayName("Should translate generic RestClientException to EXTERNAL_SERVICE_INVALID_RESPONSE")
    void execute_ShouldTranslateToInvalidResponse_WhenRestClientExceptionIsThrown() {
        RestClientException clientException = new RestClientException("Deserialization error");

        ExternalServiceException exception = assertThrows(
                ExternalServiceException.class,
                () -> ExternalServiceExceptionTranslator.execute(SERVICE_NAME, () -> {
                    throw clientException;
                })
        );

        assertEquals(SERVICE_NAME, exception.getServiceName());
        assertEquals(ExceptionResponse.EXTERNAL_SERVICE_INVALID_RESPONSE, exception.getResponse());
        assertEquals("User service returned an invalid response.", exception.getMessage());
        assertSame(clientException, exception.getCause());
    }

    @Test
    @DisplayName("Should return response when non-null")
    void requireNonNullResponse_ShouldReturnResponse_WhenNotNull() {
        Boolean result = ExternalServiceExceptionTranslator.requireNonNullResponse(Boolean.FALSE, SERVICE_NAME);

        assertEquals(Boolean.FALSE, result);
    }

    @Test
    @DisplayName("Should throw ExternalServiceException with EXTERNAL_SERVICE_INVALID_RESPONSE when response is null")
    void requireNonNullResponse_ShouldThrowInvalidResponse_WhenNull() {
        ExternalServiceException exception = assertThrows(
                ExternalServiceException.class,
                () -> ExternalServiceExceptionTranslator.requireNonNullResponse(null, SERVICE_NAME)
        );

        assertEquals(SERVICE_NAME, exception.getServiceName());
        assertEquals(ExceptionResponse.EXTERNAL_SERVICE_INVALID_RESPONSE, exception.getResponse());
        assertEquals("User service returned an empty response.", exception.getMessage());
    }

}
