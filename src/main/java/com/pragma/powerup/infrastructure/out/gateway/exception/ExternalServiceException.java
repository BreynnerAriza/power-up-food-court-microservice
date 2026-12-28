package com.pragma.powerup.infrastructure.out.gateway.exception;

import com.pragma.powerup.infrastructure.exceptionhandler.ExceptionResponse;

public class ExternalServiceException extends RuntimeException {

    private final String serviceName;
    private final ExceptionResponse response;
    private final String errorCode;

    public ExternalServiceException(String serviceName, ExceptionResponse response, String message) {
        this(serviceName, response, null, message, null);
    }

    public ExternalServiceException(String serviceName, ExceptionResponse response, String message, Throwable cause) {
        this(serviceName, response, null, message, cause);
    }

    public ExternalServiceException(
            String serviceName,
            ExceptionResponse response,
            String errorCode,
            String message,
            Throwable cause
    ) {
        super(message, cause);
        this.serviceName = serviceName;
        this.response = response;
        this.errorCode = errorCode;
    }

    public String getServiceName() {
        return serviceName;
    }

    public ExceptionResponse getResponse() {
        return response;
    }

    public String getErrorCode() {
        return errorCode;
    }

}
