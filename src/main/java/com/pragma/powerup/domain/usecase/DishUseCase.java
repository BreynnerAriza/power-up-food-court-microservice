package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.api.IDishServicePort;
import com.pragma.powerup.domain.constants.DishConstants;
import com.pragma.powerup.domain.exception.DomainErrorCode;
import com.pragma.powerup.domain.exception.ResourceNotFoundException;
import com.pragma.powerup.domain.model.DishModel;
import com.pragma.powerup.domain.spi.ICategoryPersistencePort;
import com.pragma.powerup.domain.spi.IDishPersistencePort;
import com.pragma.powerup.domain.spi.IRestaurantPersistencePort;
import com.pragma.powerup.domain.validator.DishValidator;

public class DishUseCase implements IDishServicePort {

    private final IDishPersistencePort dishPersistencePort;
    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final ICategoryPersistencePort categoryPersistencePort;

    public DishUseCase(
            IDishPersistencePort dishPersistencePort,
            IRestaurantPersistencePort restaurantPersistencePort,
            ICategoryPersistencePort categoryPersistencePort
    ) {
        this.dishPersistencePort = dishPersistencePort;
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.categoryPersistencePort = categoryPersistencePort;
    }

    @Override
    public void saveDish(DishModel dishModel) {
        DishValidator.validateNewDish(dishModel);
        validateRestaurantExists(dishModel.getRestaurantId());
        validateCategoryExists(dishModel.getCategoryId());
        dishModel.markAsActive();

        dishPersistencePort.saveDish(dishModel);
    }

    @Override
    public void updateDish(Long dishId, DishModel dishModel) {
        DishValidator.validateUpdateDish(dishId, dishModel);
        DishModel existingDish = dishPersistencePort.findById(dishId).orElseThrow(
                () -> new ResourceNotFoundException(
                        DomainErrorCode.DISH_NOT_FOUND,
                        String.format(DishConstants.ErrorMessages.DISH_NOT_FOUND, dishId)
                )
        );
        existingDish.updateDetails(dishModel.getPrice(), dishModel.getDescription());

        dishPersistencePort.saveDish(existingDish);
    }

    private void validateRestaurantExists(Long restaurantId) {
        if (!restaurantPersistencePort.existsById(restaurantId)) {
            throw new ResourceNotFoundException(
                    DomainErrorCode.RESTAURANT_NOT_FOUND,
                    String.format(DishConstants.ErrorMessages.RESTAURANT_NOT_FOUND, restaurantId)
            );
        }
    }

    private void validateCategoryExists(Long categoryId) {
        if (!categoryPersistencePort.existsById(categoryId)) {
            throw new ResourceNotFoundException(
                    DomainErrorCode.CATEGORY_NOT_FOUND,
                    String.format(DishConstants.ErrorMessages.CATEGORY_NOT_FOUND, categoryId)
            );
        }
    }

}
