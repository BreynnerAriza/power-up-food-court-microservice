package com.pragma.powerup.infrastructure.out.gateway.adapter;

import com.pragma.powerup.domain.constants.RestaurantConstants;
import com.pragma.powerup.domain.exception.DomainErrorCode;
import com.pragma.powerup.infrastructure.exceptionhandler.ExceptionResponse;
import com.pragma.powerup.infrastructure.out.gateway.client.IUserHttpClient;
import com.pragma.powerup.infrastructure.out.gateway.exception.ExternalServiceException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserGatewayAdapterTest {

    @Mock
    private IUserHttpClient userHttpClient;

    @InjectMocks
    private UserGatewayAdapter userGatewayAdapter;

    @Test
    @DisplayName("Should return true when user HTTP client returns true")
    void isOwner_ShouldReturnTrue_WhenClientReturnsTrue() {
        when(userHttpClient.isOwner(2L)).thenReturn(Boolean.TRUE);

        boolean result = userGatewayAdapter.isOwner(2L);

        assertTrue(result);
        verify(userHttpClient).isOwner(2L);
    }

    @Test
    @DisplayName("Should return false when user HTTP client returns false")
    void isOwner_ShouldReturnFalse_WhenClientReturnsFalse() {
        when(userHttpClient.isOwner(2L)).thenReturn(Boolean.FALSE);

        boolean result = userGatewayAdapter.isOwner(2L);

        assertFalse(result);
        verify(userHttpClient).isOwner(2L);
    }

    @Test
    @DisplayName("Should throw ExternalServiceException with EXTERNAL_SERVICE_INVALID_RESPONSE when client returns null")
    void isOwner_ShouldThrowInvalidResponse_WhenClientReturnsNull() {
        when(userHttpClient.isOwner(2L)).thenReturn(null);

        ExternalServiceException exception = assertThrows(
                ExternalServiceException.class,
                () -> userGatewayAdapter.isOwner(2L)
        );

        assertEquals("User service", exception.getServiceName());
        assertEquals(ExceptionResponse.EXTERNAL_SERVICE_INVALID_RESPONSE, exception.getResponse());
        verify(userHttpClient).isOwner(2L);
    }

    @Test
    @DisplayName("Should throw NO_DATA_FOUND with OWNER_NOT_FOUND code when 404 includes USER_NOT_FOUND code")
    void isOwner_ShouldThrowOwnerNotFound_When404IncludesUserNotFoundCode() {
        String body = "{\"type\":\"https://httpstatuses.com/404\",\"title\":\"Resource not found\",\"status\":404,\"code\":\"USER_NOT_FOUND\",\"detail\":\"User with id '99' does not exist.\"}";
        HttpClientErrorException notFoundException = HttpClientErrorException.create(
                HttpStatus.NOT_FOUND,
                "Not Found",
                HttpHeaders.EMPTY,
                body.getBytes(StandardCharsets.UTF_8),
                StandardCharsets.UTF_8
        );
        when(userHttpClient.isOwner(99L)).thenThrow(notFoundException);

        ExternalServiceException exception = assertThrows(
                ExternalServiceException.class,
                () -> userGatewayAdapter.isOwner(99L)
        );

        assertEquals("User service", exception.getServiceName());
        assertEquals(ExceptionResponse.NO_DATA_FOUND, exception.getResponse());
        assertEquals(DomainErrorCode.OWNER_NOT_FOUND.name(), exception.getErrorCode());
        assertEquals(String.format(RestaurantConstants.ErrorMessages.OWNER_NOT_FOUND, 99L), exception.getMessage());
        verify(userHttpClient).isOwner(99L);
    }

    @Test
    @DisplayName("Should propagate EXTERNAL_SERVICE_REQUEST_REJECTED when 404 lacks USER_NOT_FOUND code")
    void isOwner_ShouldPropagateBadGateway_When404LacksUserNotFoundCode() {
        String body = "{\"status\":404,\"error\":\"Not Found\",\"detail\":\"No static resource api/v1/user/99/is-owner.\"}";
        HttpClientErrorException notFoundException = HttpClientErrorException.create(
                HttpStatus.NOT_FOUND,
                "Not Found",
                HttpHeaders.EMPTY,
                body.getBytes(StandardCharsets.UTF_8),
                StandardCharsets.UTF_8
        );
        when(userHttpClient.isOwner(99L)).thenThrow(notFoundException);

        ExternalServiceException exception = assertThrows(
                ExternalServiceException.class,
                () -> userGatewayAdapter.isOwner(99L)
        );

        assertEquals("User service", exception.getServiceName());
        assertEquals(ExceptionResponse.EXTERNAL_SERVICE_REQUEST_REJECTED, exception.getResponse());
        assertNull(exception.getErrorCode());
        assertEquals("User service request failed.", exception.getMessage());
        verify(userHttpClient).isOwner(99L);
    }

    @Test
    @DisplayName("Should throw ExternalServiceException with EXTERNAL_SERVICE_TIMEOUT when user HTTP client times out")
    void isOwner_ShouldThrowTimeout_WhenClientTimesOut() {
        when(userHttpClient.isOwner(2L))
                .thenThrow(new ResourceAccessException("Read timed out", new SocketTimeoutException("read timed out")));

        ExternalServiceException exception = assertThrows(
                ExternalServiceException.class,
                () -> userGatewayAdapter.isOwner(2L)
        );

        assertEquals("User service", exception.getServiceName());
        assertEquals(ExceptionResponse.EXTERNAL_SERVICE_TIMEOUT, exception.getResponse());
        verify(userHttpClient).isOwner(2L);
    }

}
