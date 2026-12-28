package com.pragma.powerup.infrastructure.out.gateway.adapter;

import com.pragma.powerup.domain.constants.RestaurantConstants;
import com.pragma.powerup.domain.exception.DomainErrorCode;
import com.pragma.powerup.domain.spi.IUserGatewayPort;
import com.pragma.powerup.infrastructure.exceptionhandler.ExceptionResponse;
import com.pragma.powerup.infrastructure.out.gateway.client.IUserHttpClient;
import com.pragma.powerup.infrastructure.out.gateway.constants.UserServiceErrorConstants;
import com.pragma.powerup.infrastructure.out.gateway.support.ExternalServiceExceptionTranslator;
import com.pragma.powerup.infrastructure.out.gateway.support.ExternalServiceExceptionTranslator.MappedError;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@RequiredArgsConstructor
public class UserGatewayAdapter implements IUserGatewayPort {

    private static final String SERVICE_NAME = "User service";

    private final IUserHttpClient userHttpClient;

    @Override
    public boolean isOwner(Long userId) {
        Boolean response = ExternalServiceExceptionTranslator.execute(
                SERVICE_NAME,
                () -> userHttpClient.isOwner(userId),
                Map.of(
                        UserServiceErrorConstants.USER_NOT_FOUND_CODE,
                        new MappedError(
                                ExceptionResponse.NO_DATA_FOUND,
                                DomainErrorCode.OWNER_NOT_FOUND.name(),
                                String.format(RestaurantConstants.ErrorMessages.OWNER_NOT_FOUND, userId)
                        )
                )
        );
        return ExternalServiceExceptionTranslator.requireNonNullResponse(response, SERVICE_NAME);
    }

}
