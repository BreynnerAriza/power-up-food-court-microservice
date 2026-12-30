package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.constants.DishConstants;
import com.pragma.powerup.domain.exception.DomainErrorCode;
import com.pragma.powerup.domain.exception.InvalidDataException;
import com.pragma.powerup.domain.exception.ResourceNotFoundException;
import com.pragma.powerup.domain.model.DishModel;
import com.pragma.powerup.domain.spi.ICategoryPersistencePort;
import com.pragma.powerup.domain.spi.IDishPersistencePort;
import com.pragma.powerup.domain.spi.IRestaurantPersistencePort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DishUseCaseTest {

    @Mock
    private IDishPersistencePort dishPersistencePort;

    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;

    @Mock
    private ICategoryPersistencePort categoryPersistencePort;

    @InjectMocks
    private DishUseCase dishUseCase;

    @Test
    @DisplayName("Should save dish with active set to true when data is valid and restaurant and category exist")
    void saveDish_ShouldSaveDishAsActive_WhenDataIsValid() {
        DishModel dish = buildValidDish();
        dish.setActive(false);

        ArgumentCaptor<DishModel> dishCaptor = ArgumentCaptor.forClass(DishModel.class);

        when(restaurantPersistencePort.existsById(dish.getRestaurantId())).thenReturn(true);
        when(categoryPersistencePort.existsById(dish.getCategoryId())).thenReturn(true);

        dishUseCase.saveDish(dish);

        verify(restaurantPersistencePort).existsById(2L);
        verify(categoryPersistencePort).existsById(1L);
        verify(dishPersistencePort).saveDish(dishCaptor.capture());

        DishModel savedArgument = dishCaptor.getValue();
        assertTrue(savedArgument.getActive());
        assertEquals("Bandeja Paisa", savedArgument.getName());
        assertEquals(32000, savedArgument.getPrice());
        assertEquals("Frijoles, arroz, carne molida y huevo", savedArgument.getDescription());
        assertEquals("https://example.com/bandeja-paisa.png", savedArgument.getImageUrl());
        assertEquals(1L, savedArgument.getCategoryId());
        assertEquals(2L, savedArgument.getRestaurantId());
    }

    @Test
    @DisplayName("Should throw InvalidDataException without calling ports when dish is null")
    void saveDish_ShouldThrowInvalidDataException_WhenDishIsNull() {
        DishModel dish = null;

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> dishUseCase.saveDish(dish)
        );

        assertEquals(DomainErrorCode.INVALID_DISH_DATA, exception.getCode());
        assertEquals(DishConstants.ErrorMessages.DISH_DATA_REQUIRED, exception.getMessage());
        verifyNoInteractions(dishPersistencePort, restaurantPersistencePort, categoryPersistencePort);
    }

    @Test
    @DisplayName("Should throw InvalidDataException without calling ports when dish data is invalid")
    void saveDish_ShouldThrowInvalidDataException_WhenDishDataIsInvalid() {
        DishModel dish = buildValidDish();
        dish.setPrice(0);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> dishUseCase.saveDish(dish)
        );

        assertEquals(DomainErrorCode.INVALID_DISH_DATA, exception.getCode());
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.PRICE_MUST_BE_POSITIVE));
        verifyNoInteractions(dishPersistencePort, restaurantPersistencePort, categoryPersistencePort);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when restaurant does not exist")
    void saveDish_ShouldThrowResourceNotFoundException_WhenRestaurantDoesNotExist() {
        DishModel dish = buildValidDish();
        when(restaurantPersistencePort.existsById(dish.getRestaurantId())).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> dishUseCase.saveDish(dish)
        );

        assertEquals(DomainErrorCode.RESTAURANT_NOT_FOUND, exception.getCode());
        assertEquals(
                String.format(DishConstants.ErrorMessages.RESTAURANT_NOT_FOUND, dish.getRestaurantId()),
                exception.getMessage()
        );
        verify(restaurantPersistencePort).existsById(dish.getRestaurantId());
        verifyNoInteractions(categoryPersistencePort, dishPersistencePort);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when category does not exist")
    void saveDish_ShouldThrowResourceNotFoundException_WhenCategoryDoesNotExist() {
        DishModel dish = buildValidDish();
        when(restaurantPersistencePort.existsById(dish.getRestaurantId())).thenReturn(true);
        when(categoryPersistencePort.existsById(dish.getCategoryId())).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> dishUseCase.saveDish(dish)
        );

        assertEquals(DomainErrorCode.CATEGORY_NOT_FOUND, exception.getCode());
        assertEquals(
                String.format(DishConstants.ErrorMessages.CATEGORY_NOT_FOUND, dish.getCategoryId()),
                exception.getMessage()
        );
        verify(restaurantPersistencePort).existsById(dish.getRestaurantId());
        verify(categoryPersistencePort).existsById(dish.getCategoryId());
        verify(dishPersistencePort, never()).saveDish(any());
    }

    @Test
    @DisplayName("Should update only price and description when dish exists and update data is valid")
    void updateDish_ShouldUpdateOnlyPriceAndDescription_WhenDishExists() {
        DishModel existingDish = buildValidDish();
        existingDish.setId(10L);
        existingDish.setActive(true);

        DishModel updateRequest = new DishModel();
        updateRequest.setPrice(38000);
        updateRequest.setDescription("Nueva descripcion");
        updateRequest.setName("Nombre ignorado");
        updateRequest.setImageUrl("https://example.com/ignored.png");
        updateRequest.setCategoryId(99L);
        updateRequest.setRestaurantId(99L);
        updateRequest.setActive(false);

        ArgumentCaptor<DishModel> dishCaptor = ArgumentCaptor.forClass(DishModel.class);

        when(dishPersistencePort.findById(10L)).thenReturn(Optional.of(existingDish));

        dishUseCase.updateDish(10L, updateRequest);

        verify(dishPersistencePort).findById(10L);
        verify(dishPersistencePort).saveDish(dishCaptor.capture());

        DishModel savedArgument = dishCaptor.getValue();
        assertEquals(10L, savedArgument.getId());
        assertEquals(38000, savedArgument.getPrice());
        assertEquals("Nueva descripcion", savedArgument.getDescription());
        assertEquals("Bandeja Paisa", savedArgument.getName());
        assertEquals("https://example.com/bandeja-paisa.png", savedArgument.getImageUrl());
        assertEquals(1L, savedArgument.getCategoryId());
        assertEquals(2L, savedArgument.getRestaurantId());
        assertTrue(savedArgument.getActive());
        verifyNoInteractions(restaurantPersistencePort, categoryPersistencePort);
    }

    @Test
    @DisplayName("Should throw InvalidDataException without calling ports when update data is invalid")
    void updateDish_ShouldThrowInvalidDataException_WhenUpdateDataIsInvalid() {
        DishModel invalidUpdate = new DishModel();
        invalidUpdate.setPrice(-500);
        invalidUpdate.setDescription(" ");

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> dishUseCase.updateDish(10L, invalidUpdate)
        );

        assertEquals(DomainErrorCode.INVALID_DISH_DATA, exception.getCode());
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.PRICE_MUST_BE_POSITIVE));
        assertTrue(exception.getErrors().contains(DishConstants.ErrorMessages.DESCRIPTION_REQUIRED));
        verifyNoInteractions(dishPersistencePort, restaurantPersistencePort, categoryPersistencePort);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when dish to update does not exist")
    void updateDish_ShouldThrowResourceNotFoundException_WhenDishDoesNotExist() {
        DishModel updateRequest = new DishModel();
        updateRequest.setPrice(38000);
        updateRequest.setDescription("Nueva descripcion");

        when(dishPersistencePort.findById(10L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> dishUseCase.updateDish(10L, updateRequest)
        );

        assertEquals(DomainErrorCode.DISH_NOT_FOUND, exception.getCode());
        assertEquals(String.format(DishConstants.ErrorMessages.DISH_NOT_FOUND, 10L), exception.getMessage());
        verify(dishPersistencePort).findById(10L);
        verify(dishPersistencePort, never()).saveDish(any());
        verifyNoInteractions(restaurantPersistencePort, categoryPersistencePort);
    }

    private DishModel buildValidDish() {
        DishModel dish = new DishModel();
        dish.setName("Bandeja Paisa");
        dish.setPrice(32000);
        dish.setDescription("Frijoles, arroz, carne molida y huevo");
        dish.setImageUrl("https://example.com/bandeja-paisa.png");
        dish.setCategoryId(1L);
        dish.setRestaurantId(2L);
        return dish;
    }

}
