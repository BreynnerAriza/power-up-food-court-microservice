package com.pragma.powerup.infrastructure.exceptionhandler;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.net.URI;

@Getter
public enum ExceptionResponse {

    NO_DATA_FOUND(HttpStatus.NOT_FOUND, "No data found", "https://httpstatuses.com/404"),
    RESOURCE_ALREADY_EXISTS(HttpStatus.CONFLICT, "Resource already exists", "https://httpstatuses.com/409"),
    INVALID_DATA(HttpStatus.BAD_REQUEST, "Invalid data", "https://httpstatuses.com/400"),
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Validation error", "https://httpstatuses.com/400"),
    MALFORMED_JSON(HttpStatus.BAD_REQUEST, "Malformed JSON", "https://httpstatuses.com/400"),
    EXTERNAL_SERVICE_AUTHENTICATION_FAILURE(HttpStatus.BAD_GATEWAY, "External service authentication failure", "https://httpstatuses.com/502"),
    EXTERNAL_SERVICE_ACCESS_DENIED(HttpStatus.BAD_GATEWAY, "External service access denied", "https://httpstatuses.com/502"),
    EXTERNAL_SERVICE_INVALID_RESPONSE(HttpStatus.BAD_GATEWAY, "External service invalid response", "https://httpstatuses.com/502"),
    EXTERNAL_SERVICE_REQUEST_REJECTED(HttpStatus.BAD_GATEWAY, "External service request rejected", "https://httpstatuses.com/502"),
    EXTERNAL_SERVICE_RATE_LIMITED(HttpStatus.SERVICE_UNAVAILABLE, "External service rate limited", "https://httpstatuses.com/503"),
    EXTERNAL_SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "External service unavailable", "https://httpstatuses.com/503"),
    EXTERNAL_SERVICE_TIMEOUT(HttpStatus.GATEWAY_TIMEOUT, "External service timeout", "https://httpstatuses.com/504");

    private final HttpStatus status;
    private final String title;
    private final String uri;

    ExceptionResponse(HttpStatus status, String title, String uri) {
        this.status = status;
        this.title = title;
        this.uri = uri;
    }

    public URI getTypeUri() {
        return URI.create(uri);
    }

}
