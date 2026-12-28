package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.api.IRestaurantServicePort;
import com.pragma.powerup.domain.constants.RestaurantConstants;
import com.pragma.powerup.domain.exception.DomainErrorCode;
import com.pragma.powerup.domain.exception.InvalidDataException;
import com.pragma.powerup.domain.exception.ResourceAlreadyExistsException;
import com.pragma.powerup.domain.model.RestaurantModel;
import com.pragma.powerup.domain.spi.IRestaurantPersistencePort;
import com.pragma.powerup.domain.spi.IUserGatewayPort;
import com.pragma.powerup.domain.validator.RestaurantValidator;

public class RestaurantUseCase implements IRestaurantServicePort {

    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IUserGatewayPort userGatewayPort;

    public RestaurantUseCase(
            IRestaurantPersistencePort restaurantPersistencePort,
            IUserGatewayPort userGatewayPort
    ) {
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.userGatewayPort = userGatewayPort;
    }

    @Override
    public RestaurantModel saveRestaurant(RestaurantModel restaurantModel) {
        RestaurantValidator.validateNewRestaurant(restaurantModel);
        validateRestaurantDoesNotExist(restaurantModel);
        validateOwner(restaurantModel.getOwnerId());

        return restaurantPersistencePort.saveRestaurant(restaurantModel);
    }

    private void validateRestaurantDoesNotExist(RestaurantModel restaurantModel) {
        if (restaurantPersistencePort.existsNit(restaurantModel.getNit())) {
            throw new ResourceAlreadyExistsException(
                    DomainErrorCode.RESTAURANT_NIT_ALREADY_EXISTS,
                    String.format(RestaurantConstants.ErrorMessages.NIT_ALREADY_EXISTS, restaurantModel.getNit())
            );
        }
    }

    private void validateOwner(Long ownerId) {
        if (!userGatewayPort.isOwner(ownerId)) {
            throw new InvalidDataException(
                    DomainErrorCode.OWNER_ROLE_INVALID,
                    String.format(RestaurantConstants.ErrorMessages.OWNER_NOT_VALID, ownerId)
            );
        }
    }

}
