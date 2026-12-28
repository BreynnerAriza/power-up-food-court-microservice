package com.pragma.powerup.domain.validator;

import com.pragma.powerup.domain.constants.RestaurantConstants;
import com.pragma.powerup.domain.exception.InvalidDataException;
import com.pragma.powerup.domain.model.RestaurantModel;

import java.util.ArrayList;
import java.util.List;

public class RestaurantValidator {

    private RestaurantValidator() {
        throw new IllegalStateException("Utility / Validator class");
    }

    public static void validateNewRestaurant(RestaurantModel restaurant) {
        if (restaurant == null) {
            throw new InvalidDataException(RestaurantConstants.ErrorMessages.RESTAURANT_DATA_REQUIRED);
        }

        List<String> errors = new ArrayList<>();

        validateName(restaurant.getName(), errors);
        validateAddress(restaurant.getAddress(), errors);
        validatePhone(restaurant.getPhone(), errors);
        validateLogoUrl(restaurant.getLogoUrl(), errors);
        validateNit(restaurant.getNit(), errors);
        validateOwnerId(restaurant.getOwnerId(), errors);

        if (!errors.isEmpty()) {
            throw new InvalidDataException(errors);
        }
    }

    private static void validateName(String name, List<String> errors) {
        if (isNullOrBlank(name)) {
            errors.add(RestaurantConstants.ErrorMessages.NAME_REQUIRED);
        } else if (name.trim().matches(RestaurantConstants.Rules.NAME_ONLY_NUMBERS_REGEX)) {
            errors.add(RestaurantConstants.ErrorMessages.NAME_ONLY_NUMBERS);
        }
    }

    private static void validateAddress(String address, List<String> errors) {
        if (isNullOrBlank(address)) {
            errors.add(RestaurantConstants.ErrorMessages.ADDRESS_REQUIRED);
        }
    }

    private static void validatePhone(String phone, List<String> errors) {
        if (isNullOrBlank(phone)) {
            errors.add(RestaurantConstants.ErrorMessages.PHONE_REQUIRED);
        } else if (!phone.matches(RestaurantConstants.Rules.PHONE_REGEX)) {
            errors.add(RestaurantConstants.ErrorMessages.PHONE_INVALID_FORMAT);
        }
    }

    private static void validateLogoUrl(String logoUrl, List<String> errors) {
        if (isNullOrBlank(logoUrl)) {
            errors.add(RestaurantConstants.ErrorMessages.LOGO_URL_REQUIRED);
        }
    }

    private static void validateNit(String nit, List<String> errors) {
        if (isNullOrBlank(nit)) {
            errors.add(RestaurantConstants.ErrorMessages.NIT_REQUIRED);
        } else if (!nit.matches(RestaurantConstants.Rules.NIT_REGEX)) {
            errors.add(RestaurantConstants.ErrorMessages.NIT_INVALID_FORMAT);
        }
    }

    private static void validateOwnerId(Long ownerId, List<String> errors) {
        if (ownerId == null) {
            errors.add(RestaurantConstants.ErrorMessages.OWNER_ID_REQUIRED);
        }
    }

    private static boolean isNullOrBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

}
