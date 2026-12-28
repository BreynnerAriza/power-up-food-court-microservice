package com.pragma.powerup.infrastructure.configuration;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;
import java.time.Duration;

@Getter
@ConfigurationProperties(prefix = "clients.user-service")
public class UserClientProperties {

    private final URI url;
    private final Duration connectTimeout;
    private final Duration readTimeout;

    public UserClientProperties(
            URI url,
            Duration connectTimeout,
            Duration readTimeout
    ) {
        if (url == null || url.getHost() == null || (!"http".equalsIgnoreCase(url.getScheme()) && !"https".equalsIgnoreCase(url.getScheme()))) {
            throw new IllegalArgumentException("User service URL must be a valid HTTP URL");
        }

        validateTimeout(connectTimeout, "connectTimeout");
        validateTimeout(readTimeout, "readTimeout");

        this.url = url;
        this.connectTimeout = connectTimeout;
        this.readTimeout = readTimeout;
    }

    private static void validateTimeout(
            Duration timeout,
            String property
    ) {
        if (timeout == null || timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException(property + " must be greater than zero");
        }
    }

}
