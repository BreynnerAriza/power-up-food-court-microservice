package com.pragma.powerup.domain.validator;

import com.pragma.powerup.domain.constants.DishConstants;
import com.pragma.powerup.domain.exception.DomainErrorCode;
import com.pragma.powerup.domain.exception.InvalidDataException;
import com.pragma.powerup.domain.model.DishModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DishValidatorTest {

    @Test
    @DisplayName("Should pass validation when all new dish fields are valid")
    void validateNewDish_ShouldNotThrow_WhenDishIsValid() {
        DishModel dish = buildValidDish();

        assertDoesNotThrow(() -> DishValidator.validateNewDish(dish));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 15000, Integer.MAX_VALUE})
    @DisplayName("Should pass validation when price is a positive integer boundary")
    void validateNewDish_ShouldNotThrow_WhenPriceIsPositive(int price) {
        DishModel dish = buildValidDish();
        dish.setPrice(price);

        assertDoesNotThrow(() -> DishValidator.validateNewDish(dish));
    }

    @Test
    @DisplayName("Should throw InvalidDataException with INVALID_DISH_DATA when dish is null")
    void validateNewDish_ShouldThrowException_WhenDishIsNull() {
        DishModel dish = null;

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> DishValidator.validateNewDish(dish)
        );

        assertEquals(DomainErrorCode.INVALID_DISH_DATA, exception.getCode());
        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.DISH_DATA_REQUIRED));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("Should throw InvalidDataException when name is null, empty, or blank")
    void validateNewDish_ShouldThrowException_WhenNameIsNullOrBlank(String name) {
        DishModel dish = buildValidDish();
        dish.setName(name);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> DishValidator.validateNewDish(dish)
        );

        assertEquals(DomainErrorCode.INVALID_DISH_DATA, exception.getCode());
        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.NAME_REQUIRED));
    }

    @Test
    @DisplayName("Should throw InvalidDataException when price is null")
    void validateNewDish_ShouldThrowException_WhenPriceIsNull() {
        DishModel dish = buildValidDish();
        dish.setPrice(null);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> DishValidator.validateNewDish(dish)
        );

        assertEquals(DomainErrorCode.INVALID_DISH_DATA, exception.getCode());
        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.PRICE_REQUIRED));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -10000})
    @DisplayName("Should throw InvalidDataException when price is zero or negative")
    void validateNewDish_ShouldThrowException_WhenPriceIsNotPositive(int price) {
        DishModel dish = buildValidDish();
        dish.setPrice(price);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> DishValidator.validateNewDish(dish)
        );

        assertEquals(DomainErrorCode.INVALID_DISH_DATA, exception.getCode());
        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.PRICE_MUST_BE_POSITIVE));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("Should throw InvalidDataException when description is null, empty, or blank")
    void validateNewDish_ShouldThrowException_WhenDescriptionIsNullOrBlank(String description) {
        DishModel dish = buildValidDish();
        dish.setDescription(description);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> DishValidator.validateNewDish(dish)
        );

        assertEquals(DomainErrorCode.INVALID_DISH_DATA, exception.getCode());
        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.DESCRIPTION_REQUIRED));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("Should throw InvalidDataException when image URL is null, empty, or blank")
    void validateNewDish_ShouldThrowException_WhenImageUrlIsNullOrBlank(String imageUrl) {
        DishModel dish = buildValidDish();
        dish.setImageUrl(imageUrl);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> DishValidator.validateNewDish(dish)
        );

        assertEquals(DomainErrorCode.INVALID_DISH_DATA, exception.getCode());
        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.IMAGE_URL_REQUIRED));
    }

    @Test
    @DisplayName("Should throw InvalidDataException when category ID is null")
    void validateNewDish_ShouldThrowException_WhenCategoryIdIsNull() {
        DishModel dish = buildValidDish();
        dish.setCategoryId(null);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> DishValidator.validateNewDish(dish)
        );

        assertEquals(DomainErrorCode.INVALID_DISH_DATA, exception.getCode());
        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.CATEGORY_ID_REQUIRED));
    }

    @Test
    @DisplayName("Should throw InvalidDataException when restaurant ID is null")
    void validateNewDish_ShouldThrowException_WhenRestaurantIdIsNull() {
        DishModel dish = buildValidDish();
        dish.setRestaurantId(null);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> DishValidator.validateNewDish(dish)
        );

        assertEquals(DomainErrorCode.INVALID_DISH_DATA, exception.getCode());
        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.RESTAURANT_ID_REQUIRED));
    }

    @Test
    @DisplayName("Should collect all validation errors when all required fields are missing")
    void validateNewDish_ShouldCollectAllErrors_WhenAllFieldsAreMissing() {
        DishModel dish = new DishModel();

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> DishValidator.validateNewDish(dish)
        );

        assertEquals(DomainErrorCode.INVALID_DISH_DATA, exception.getCode());
        assertEquals(6, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.NAME_REQUIRED));
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.PRICE_REQUIRED));
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.DESCRIPTION_REQUIRED));
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.IMAGE_URL_REQUIRED));
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.CATEGORY_ID_REQUIRED));
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.RESTAURANT_ID_REQUIRED));
    }

    @Test
    @DisplayName("Should pass validation when update dish fields are valid")
    void validateUpdateDish_ShouldNotThrow_WhenDataIsValid() {
        DishModel dish = new DishModel();
        dish.setPrice(35000);
        dish.setDescription("Descripcion actualizada");

        assertDoesNotThrow(() -> DishValidator.validateUpdateDish(1L, dish));
    }

    @Test
    @DisplayName("Should throw InvalidDataException when dish ID and dish model are null on update")
    void validateUpdateDish_ShouldCollectErrors_WhenDishIdAndDishAreNull() {
        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> DishValidator.validateUpdateDish(null, null)
        );

        assertEquals(DomainErrorCode.INVALID_DISH_DATA, exception.getCode());
        assertEquals(2, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.DISH_ID_REQUIRED));
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.DISH_DATA_REQUIRED));
    }

    @Test
    @DisplayName("Should throw InvalidDataException when price is null or not positive on update")
    void validateUpdateDish_ShouldThrowException_WhenPriceIsInvalid() {
        DishModel nullPriceDish = new DishModel();
        nullPriceDish.setDescription("Descripcion actualizada");

        InvalidDataException nullPriceException = assertThrows(
                InvalidDataException.class,
                () -> DishValidator.validateUpdateDish(1L, nullPriceDish)
        );
        assertEquals(DomainErrorCode.INVALID_DISH_DATA, nullPriceException.getCode());
        assertEquals(1, nullPriceException.getErrors().size());
        assertTrue(nullPriceException.getErrors().contains(DishConstants.ErrorMessages.PRICE_REQUIRED));

        DishModel zeroPriceDish = new DishModel();
        zeroPriceDish.setPrice(0);
        zeroPriceDish.setDescription("Descripcion actualizada");

        InvalidDataException zeroPriceException = assertThrows(
                InvalidDataException.class,
                () -> DishValidator.validateUpdateDish(1L, zeroPriceDish)
        );
        assertEquals(DomainErrorCode.INVALID_DISH_DATA, zeroPriceException.getCode());
        assertEquals(1, zeroPriceException.getErrors().size());
        assertTrue(zeroPriceException.getErrors().contains(DishConstants.ErrorMessages.PRICE_MUST_BE_POSITIVE));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("Should throw InvalidDataException when description is null, empty, or blank on update")
    void validateUpdateDish_ShouldThrowException_WhenDescriptionIsNullOrBlank(String description) {
        DishModel dish = new DishModel();
        dish.setPrice(35000);
        dish.setDescription(description);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> DishValidator.validateUpdateDish(1L, dish)
        );

        assertEquals(DomainErrorCode.INVALID_DISH_DATA, exception.getCode());
        assertEquals(1, exception.getErrors().size());
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.DESCRIPTION_REQUIRED));
    }

    private DishModel buildValidDish() {
        DishModel dish = new DishModel();
        dish.setName("Bandeja Paisa");
        dish.setPrice(32000);
        dish.setDescription("Frijoles, arroz, carne molida, chicharron, huevo frito, platano y aguacate");
        dish.setImageUrl("https://example.com/bandeja-paisa.png");
        dish.setCategoryId(1L);
        dish.setRestaurantId(1L);
        return dish;
    }

}
