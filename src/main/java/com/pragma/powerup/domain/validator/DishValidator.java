package com.pragma.powerup.domain.validator;

import com.pragma.powerup.domain.constants.DishConstants;
import com.pragma.powerup.domain.exception.DomainErrorCode;
import com.pragma.powerup.domain.exception.InvalidDataException;
import com.pragma.powerup.domain.model.DishModel;

import java.util.ArrayList;
import java.util.List;

public class DishValidator {

    private DishValidator() {
        throw new IllegalStateException("Utility / Validator class");
    }

    public static void validateNewDish(DishModel dish) {
        if (dish == null) {
            throw new InvalidDataException(
                    DomainErrorCode.INVALID_DISH_DATA,
                    DishConstants.ErrorMessages.DISH_DATA_REQUIRED
            );
        }

        List<String> errors = new ArrayList<>();

        validateName(dish.getName(), errors);
        validatePrice(dish.getPrice(), errors);
        validateDescription(dish.getDescription(), errors);
        validateImageUrl(dish.getImageUrl(), errors);
        validateCategoryId(dish.getCategoryId(), errors);
        validateRestaurantId(dish.getRestaurantId(), errors);

        if (!errors.isEmpty()) {
            throw new InvalidDataException(DomainErrorCode.INVALID_DISH_DATA, errors);
        }
    }

    public static void validateUpdateDish(Long dishId, DishModel dish) {
        List<String> errors = new ArrayList<>();

        if (dishId == null) {
            errors.add(DishConstants.ErrorMessages.DISH_ID_REQUIRED);
        }

        if (dish == null) {
            errors.add(DishConstants.ErrorMessages.DISH_DATA_REQUIRED);
        } else {
            validatePrice(dish.getPrice(), errors);
            validateDescription(dish.getDescription(), errors);
        }

        if (!errors.isEmpty()) {
            throw new InvalidDataException(DomainErrorCode.INVALID_DISH_DATA, errors);
        }
    }

    private static void validateName(String name, List<String> errors) {
        if (isNullOrBlank(name)) {
            errors.add(DishConstants.ErrorMessages.NAME_REQUIRED);
        }
    }

    private static void validatePrice(Integer price, List<String> errors) {
        if (price == null) {
            errors.add(DishConstants.ErrorMessages.PRICE_REQUIRED);
        } else if (price <= 0) {
            errors.add(DishConstants.ErrorMessages.PRICE_MUST_BE_POSITIVE);
        }
    }

    private static void validateDescription(String description, List<String> errors) {
        if (isNullOrBlank(description)) {
            errors.add(DishConstants.ErrorMessages.DESCRIPTION_REQUIRED);
        }
    }

    private static void validateImageUrl(String imageUrl, List<String> errors) {
        if (isNullOrBlank(imageUrl)) {
            errors.add(DishConstants.ErrorMessages.IMAGE_URL_REQUIRED);
        }
    }

    private static void validateCategoryId(Long categoryId, List<String> errors) {
        if (categoryId == null) {
            errors.add(DishConstants.ErrorMessages.CATEGORY_ID_REQUIRED);
        }
    }

    private static void validateRestaurantId(Long restaurantId, List<String> errors) {
        if (restaurantId == null) {
            errors.add(DishConstants.ErrorMessages.RESTAURANT_ID_REQUIRED);
        }
    }

    private static boolean isNullOrBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

}
