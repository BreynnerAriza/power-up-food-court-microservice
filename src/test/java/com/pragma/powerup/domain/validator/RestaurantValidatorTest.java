package com.pragma.powerup.domain.validator;

import com.pragma.powerup.domain.constants.RestaurantConstants;
import com.pragma.powerup.domain.exception.InvalidDataException;
import com.pragma.powerup.domain.model.RestaurantModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RestaurantValidatorTest {

    @Test
    @DisplayName("Should pass validation when all new restaurant fields are valid")
    void validateNewRestaurant_ShouldNotThrow_WhenRestaurantIsValid() {
        RestaurantModel restaurant = buildValidRestaurant();

        assertDoesNotThrow(() -> RestaurantValidator.validateNewRestaurant(restaurant));
    }

    @ParameterizedTest
    @ValueSource(strings = {"A", "La Pizzeria", "Burger 123", "123 Burgers"})
    @DisplayName("Should pass validation when name contains non-numeric characters")
    void validateNewRestaurant_ShouldNotThrow_WhenNameIsValid(String name) {
        RestaurantModel restaurant = buildValidRestaurant();
        restaurant.setName(name);

        assertDoesNotThrow(() -> RestaurantValidator.validateNewRestaurant(restaurant));
    }

    @ParameterizedTest
    @ValueSource(strings = {"+1", "+573005698", "+573005698325", "1", "3005698325", "5730056983251"})
    @DisplayName("Should pass validation when phone matches minimum, midpoint, and maximum valid boundaries")
    void validateNewRestaurant_ShouldNotThrow_WhenPhoneIsValidBoundary(String phone) {
        RestaurantModel restaurant = buildValidRestaurant();
        restaurant.setPhone(phone);

        assertDoesNotThrow(() -> RestaurantValidator.validateNewRestaurant(restaurant));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1", "900123456", "123456789012345"})
    @DisplayName("Should pass validation when NIT contains only numeric characters")
    void validateNewRestaurant_ShouldNotThrow_WhenNitIsValidBoundary(String nit) {
        RestaurantModel restaurant = buildValidRestaurant();
        restaurant.setNit(nit);

        assertDoesNotThrow(() -> RestaurantValidator.validateNewRestaurant(restaurant));
    }

    @Test
    @DisplayName("Should throw InvalidDataException when restaurant is null")
    void validateNewRestaurant_ShouldThrowException_WhenRestaurantIsNull() {
        RestaurantModel restaurant = null;

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> RestaurantValidator.validateNewRestaurant(restaurant)
        );

        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(RestaurantConstants.ErrorMessages.RESTAURANT_DATA_REQUIRED));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("Should throw InvalidDataException when name is null, empty, or blank")
    void validateNewRestaurant_ShouldThrowException_WhenNameIsNullOrBlank(String name) {
        RestaurantModel restaurant = buildValidRestaurant();
        restaurant.setName(name);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> RestaurantValidator.validateNewRestaurant(restaurant)
        );

        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(RestaurantConstants.ErrorMessages.NAME_REQUIRED));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345", "0", "  98765  "})
    @DisplayName("Should throw InvalidDataException when name contains only numeric characters")
    void validateNewRestaurant_ShouldThrowException_WhenNameContainsOnlyNumbers(String name) {
        RestaurantModel restaurant = buildValidRestaurant();
        restaurant.setName(name);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> RestaurantValidator.validateNewRestaurant(restaurant)
        );

        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(RestaurantConstants.ErrorMessages.NAME_ONLY_NUMBERS));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("Should throw InvalidDataException when address is null, empty, or blank")
    void validateNewRestaurant_ShouldThrowException_WhenAddressIsNullOrBlank(String address) {
        RestaurantModel restaurant = buildValidRestaurant();
        restaurant.setAddress(address);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> RestaurantValidator.validateNewRestaurant(restaurant)
        );

        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(RestaurantConstants.ErrorMessages.ADDRESS_REQUIRED));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("Should throw InvalidDataException when phone is null, empty, or blank")
    void validateNewRestaurant_ShouldThrowException_WhenPhoneIsNullOrBlank(String phone) {
        RestaurantModel restaurant = buildValidRestaurant();
        restaurant.setPhone(phone);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> RestaurantValidator.validateNewRestaurant(restaurant)
        );

        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(RestaurantConstants.ErrorMessages.PHONE_REQUIRED));
    }

    @ParameterizedTest
    @ValueSource(strings = {"+", "+5730056983251", "12345678901234", "300-569-8325", "300abc", "57+3005698325"})
    @DisplayName("Should throw InvalidDataException when phone has invalid format")
    void validateNewRestaurant_ShouldThrowException_WhenPhoneHasInvalidFormat(String phone) {
        RestaurantModel restaurant = buildValidRestaurant();
        restaurant.setPhone(phone);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> RestaurantValidator.validateNewRestaurant(restaurant)
        );

        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(RestaurantConstants.ErrorMessages.PHONE_INVALID_FORMAT));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("Should throw InvalidDataException when logo URL is null, empty, or blank")
    void validateNewRestaurant_ShouldThrowException_WhenLogoUrlIsNullOrBlank(String logoUrl) {
        RestaurantModel restaurant = buildValidRestaurant();
        restaurant.setLogoUrl(logoUrl);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> RestaurantValidator.validateNewRestaurant(restaurant)
        );

        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(RestaurantConstants.ErrorMessages.LOGO_URL_REQUIRED));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("Should throw InvalidDataException when NIT is null, empty, or blank")
    void validateNewRestaurant_ShouldThrowException_WhenNitIsNullOrBlank(String nit) {
        RestaurantModel restaurant = buildValidRestaurant();
        restaurant.setNit(nit);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> RestaurantValidator.validateNewRestaurant(restaurant)
        );

        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(RestaurantConstants.ErrorMessages.NIT_REQUIRED));
    }

    @ParameterizedTest
    @ValueSource(strings = {"900ABC", "900-123", "900.123", "900 123"})
    @DisplayName("Should throw InvalidDataException when NIT has invalid format")
    void validateNewRestaurant_ShouldThrowException_WhenNitHasInvalidFormat(String nit) {
        RestaurantModel restaurant = buildValidRestaurant();
        restaurant.setNit(nit);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> RestaurantValidator.validateNewRestaurant(restaurant)
        );

        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(RestaurantConstants.ErrorMessages.NIT_INVALID_FORMAT));
    }

    @Test
    @DisplayName("Should throw InvalidDataException when owner ID is null")
    void validateNewRestaurant_ShouldThrowException_WhenOwnerIdIsNull() {
        RestaurantModel restaurant = buildValidRestaurant();
        restaurant.setOwnerId(null);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> RestaurantValidator.validateNewRestaurant(restaurant)
        );

        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(RestaurantConstants.ErrorMessages.OWNER_ID_REQUIRED));
    }

    @Test
    @DisplayName("Should collect all validation errors when all required fields are missing")
    void validateNewRestaurant_ShouldCollectAllErrors_WhenAllFieldsAreMissing() {
        RestaurantModel restaurant = new RestaurantModel();

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> RestaurantValidator.validateNewRestaurant(restaurant)
        );

        assertEquals(6, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(RestaurantConstants.ErrorMessages.NAME_REQUIRED));
        assertTrue(exception.getErrors().contains(RestaurantConstants.ErrorMessages.ADDRESS_REQUIRED));
        assertTrue(exception.getErrors().contains(RestaurantConstants.ErrorMessages.PHONE_REQUIRED));
        assertTrue(exception.getErrors().contains(RestaurantConstants.ErrorMessages.LOGO_URL_REQUIRED));
        assertTrue(exception.getErrors().contains(RestaurantConstants.ErrorMessages.NIT_REQUIRED));
        assertTrue(exception.getErrors().contains(RestaurantConstants.ErrorMessages.OWNER_ID_REQUIRED));
    }

    private RestaurantModel buildValidRestaurant() {
        RestaurantModel restaurant = new RestaurantModel();
        restaurant.setName("La Pizzeria");
        restaurant.setAddress("Calle 123 # 45-67");
        restaurant.setOwnerId(1L);
        restaurant.setPhone("+573005698325");
        restaurant.setLogoUrl("https://example.com/logo.png");
        restaurant.setNit("900123456");
        return restaurant;
    }

}
