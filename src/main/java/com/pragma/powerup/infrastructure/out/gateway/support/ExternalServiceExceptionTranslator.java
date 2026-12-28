package com.pragma.powerup.infrastructure.out.gateway.support;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pragma.powerup.infrastructure.exceptionhandler.ExceptionResponse;
import com.pragma.powerup.infrastructure.out.gateway.exception.ExternalServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.Map;
import java.util.function.Supplier;

@Slf4j
public final class ExternalServiceExceptionTranslator {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final String CODE_FIELD = "code";

    private ExternalServiceExceptionTranslator() {
        throw new IllegalStateException("Utility class");
    }

    public record MappedError(ExceptionResponse response, String errorCode, String message) {
    }

    public static <T> T execute(String serviceName, Supplier<T> action) {
        return execute(serviceName, action, Map.of());
    }

    public static <T> T execute(
            String serviceName,
            Supplier<T> action,
            Map<String, MappedError> errorMappings
    ) {
        try {
            return action.get();
        } catch (RestClientResponseException exception) {
            throw translateHttpException(serviceName, exception, errorMappings);
        } catch (ResourceAccessException exception) {
            throw translateTransportException(serviceName, exception);
        } catch (RestClientException exception) {
            log.error("External service returned an invalid response: service={}", serviceName, exception);
            throw new ExternalServiceException(
                    serviceName,
                    ExceptionResponse.EXTERNAL_SERVICE_INVALID_RESPONSE,
                    serviceName + " returned an invalid response.",
                    exception
            );
        }
    }

    public static <T> T requireNonNullResponse(T response, String serviceName) {
        if (response == null) {
            log.error("External service returned an empty response: service={}", serviceName);
            throw new ExternalServiceException(
                    serviceName,
                    ExceptionResponse.EXTERNAL_SERVICE_INVALID_RESPONSE,
                    serviceName + " returned an empty response."
            );
        }
        return response;
    }

    public static ExternalServiceException translateHttpException(
            String serviceName,
            RestClientResponseException exception,
            Map<String, MappedError> errorMappings
    ) {
        int status = exception.getStatusCode().value();
        String upstreamCode = exception.getStatusCode().is4xxClientError()
                ? extractErrorCode(serviceName, status, exception)
                : null;

        MappedError mappedError = upstreamCode != null ? errorMappings.get(upstreamCode) : null;

        if (mappedError != null) {
            log.warn(
                    "External service returned mapped business error: service={}, status={}, upstreamCode={}, mappedCode={}",
                    serviceName,
                    status,
                    upstreamCode,
                    mappedError.errorCode()
            );
            return new ExternalServiceException(
                    serviceName,
                    mappedError.response(),
                    mappedError.errorCode(),
                    mappedError.message(),
                    exception
            );
        }

        ExceptionResponse response = switch (status) {
            case 401 -> ExceptionResponse.EXTERNAL_SERVICE_AUTHENTICATION_FAILURE;
            case 403 -> ExceptionResponse.EXTERNAL_SERVICE_ACCESS_DENIED;
            case 408, 504 -> ExceptionResponse.EXTERNAL_SERVICE_TIMEOUT;
            case 429 -> ExceptionResponse.EXTERNAL_SERVICE_RATE_LIMITED;
            case 500, 502, 503 -> ExceptionResponse.EXTERNAL_SERVICE_UNAVAILABLE;
            default -> status >= 500
                    ? ExceptionResponse.EXTERNAL_SERVICE_UNAVAILABLE
                    : ExceptionResponse.EXTERNAL_SERVICE_REQUEST_REJECTED;
        };

        log.error(
                "External service HTTP error: service={}, status={}, upstreamCode={}, mappedResponse={}",
                serviceName,
                status,
                upstreamCode,
                response
        );
        log.debug("External service HTTP error stack trace: service={}", serviceName, exception);

        return new ExternalServiceException(
                serviceName,
                response,
                serviceName + " request failed.",
                exception
        );
    }

    public static ExternalServiceException translateTransportException(
            String serviceName,
            ResourceAccessException exception
    ) {
        String cause = describeRootCause(exception);

        if (isTimeout(exception)) {
            log.error("External service request timed out: service={}, cause={}", serviceName, cause);
            log.debug("External service timeout stack trace: service={}", serviceName, exception);
            return new ExternalServiceException(
                    serviceName,
                    ExceptionResponse.EXTERNAL_SERVICE_TIMEOUT,
                    serviceName + " request timed out.",
                    exception
            );
        }

        log.error("Unable to communicate with external service: service={}, cause={}", serviceName, cause);
        log.debug("External service communication failure stack trace: service={}", serviceName, exception);
        return new ExternalServiceException(
                serviceName,
                ExceptionResponse.EXTERNAL_SERVICE_UNAVAILABLE,
                "Unable to communicate with " + serviceName.toLowerCase() + ".",
                exception
        );
    }

    private static String extractErrorCode(
            String serviceName,
            int status,
            RestClientResponseException exception
    ) {
        String body = exception.getResponseBodyAsString();
        if (body.isBlank()) {
            return null;
        }
        try {
            JsonNode codeNode = OBJECT_MAPPER.readTree(body).get(CODE_FIELD);
            if (codeNode != null && codeNode.isTextual() && !codeNode.asText().isBlank()) {
                return codeNode.asText();
            }
        } catch (JsonProcessingException parseException) {
            log.warn(
                    "Could not parse error code from external service response: service={}, status={}, reason={}",
                    serviceName,
                    status,
                    parseException.getOriginalMessage()
            );
        }
        return null;
    }

    private static String describeRootCause(Throwable exception) {
        Throwable root = exception;
        while (root.getCause() != null) {
            root = root.getCause();
        }
        String message = root.getMessage();
        return message != null && !message.isBlank()
                ? root.getClass().getSimpleName() + ": " + message
                : root.getClass().getSimpleName();
    }

    private static boolean isTimeout(Throwable exception) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof HttpTimeoutException || cause instanceof SocketTimeoutException) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }

}
