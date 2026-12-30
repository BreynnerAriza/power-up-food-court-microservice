package com.pragma.powerup.application.handler.impl;

import com.pragma.powerup.application.dto.request.CreateDishRequestDto;
import com.pragma.powerup.application.mapper.IDishRequestMapper;
import com.pragma.powerup.domain.api.IDishServicePort;
import com.pragma.powerup.domain.constants.DishConstants;
import com.pragma.powerup.domain.exception.DomainErrorCode;
import com.pragma.powerup.domain.exception.ResourceNotFoundException;
import com.pragma.powerup.domain.model.DishModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DishHandlerTest {

    @Mock
    private IDishRequestMapper dishRequestMapper;

    @Mock
    private IDishServicePort dishServicePort;

    @InjectMocks
    private DishHandler dishHandler;

    @Test
    @DisplayName("Should map request and save dish when request is valid")
    void createDish_ShouldSaveDish_WhenRequestIsValid() {
        CreateDishRequestDto requestDto = buildRequestDto();
        DishModel mappedModel = buildDishModel();

        when(dishRequestMapper.toDishModel(requestDto)).thenReturn(mappedModel);

        dishHandler.createDish(requestDto);

        verify(dishRequestMapper).toDishModel(requestDto);
        verify(dishServicePort).saveDish(mappedModel);
    }

    @Test
    @DisplayName("Should propagate exception when service fails")
    void createDish_ShouldPropagateException_WhenServiceThrowsException() {
        CreateDishRequestDto requestDto = buildRequestDto();
        DishModel mappedModel = buildDishModel();
        String errorMessage = String.format(DishConstants.ErrorMessages.RESTAURANT_NOT_FOUND, requestDto.getRestaurantId());

        when(dishRequestMapper.toDishModel(requestDto)).thenReturn(mappedModel);
        doThrow(new ResourceNotFoundException(DomainErrorCode.RESTAURANT_NOT_FOUND, errorMessage))
                .when(dishServicePort).saveDish(mappedModel);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> dishHandler.createDish(requestDto)
        );

        assertEquals(errorMessage, exception.getMessage());
        verify(dishRequestMapper).toDishModel(requestDto);
        verify(dishServicePort).saveDish(mappedModel);
    }

    private CreateDishRequestDto buildRequestDto() {
        return new CreateDishRequestDto(
                "Bandeja Paisa",
                32000,
                "Frijoles, arroz, carne molida y huevo",
                "https://example.com/bandeja-paisa.png",
                1L,
                2L
        );
    }

    private DishModel buildDishModel() {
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
