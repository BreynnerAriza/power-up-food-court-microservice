package com.pragma.powerup.application.handler.impl;

import com.pragma.powerup.application.dto.request.CreateRestaurantRequestDto;
import com.pragma.powerup.application.dto.response.RestaurantCreatedResponseDto;
import com.pragma.powerup.application.mapper.IRestaurantRequestMapper;
import com.pragma.powerup.application.mapper.IRestaurantResponseMapper;
import com.pragma.powerup.domain.api.IRestaurantServicePort;
import com.pragma.powerup.domain.constants.RestaurantConstants;
import com.pragma.powerup.domain.exception.DomainErrorCode;
import com.pragma.powerup.domain.exception.ResourceAlreadyExistsException;
import com.pragma.powerup.domain.model.RestaurantModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantHandlerTest {

    @Mock
    private IRestaurantRequestMapper restaurantRequestMapper;

    @Mock
    private IRestaurantResponseMapper restaurantResponseMapper;

    @Mock
    private IRestaurantServicePort restaurantServicePort;

    @InjectMocks
    private RestaurantHandler restaurantHandler;

    @Test
    @DisplayName("Should map request, save restaurant, and return response DTO when request is valid")
    void createRestaurant_ShouldReturnRestaurantCreatedResponseDto_WhenRequestIsValid() {
        CreateRestaurantRequestDto requestDto = buildRequestDto();
        RestaurantModel mappedModel = buildRestaurantModel(null);
        RestaurantModel savedModel = buildRestaurantModel(1L);
        RestaurantCreatedResponseDto expectedResponse = buildResponseDto(1L);

        when(restaurantRequestMapper.toRestaurantModel(requestDto)).thenReturn(mappedModel);
        when(restaurantServicePort.saveRestaurant(mappedModel)).thenReturn(savedModel);
        when(restaurantResponseMapper.toRestaurantCreatedResponseDto(savedModel)).thenReturn(expectedResponse);

        RestaurantCreatedResponseDto result = restaurantHandler.createRestaurant(requestDto);

        assertNotNull(result);
        assertEquals(expectedResponse.getId(), result.getId());
        assertEquals(expectedResponse.getName(), result.getName());
        assertEquals(expectedResponse.getAddress(), result.getAddress());
        assertEquals(expectedResponse.getOwnerId(), result.getOwnerId());
        assertEquals(expectedResponse.getPhone(), result.getPhone());
        assertEquals(expectedResponse.getLogoUrl(), result.getLogoUrl());
        assertEquals(expectedResponse.getNit(), result.getNit());

        verify(restaurantRequestMapper).toRestaurantModel(requestDto);
        verify(restaurantServicePort).saveRestaurant(mappedModel);
        verify(restaurantResponseMapper).toRestaurantCreatedResponseDto(savedModel);
    }

    @Test
    @DisplayName("Should propagate exception and not map response when service fails")
    void createRestaurant_ShouldPropagateException_WhenServiceThrowsException() {
        CreateRestaurantRequestDto requestDto = buildRequestDto();
        RestaurantModel mappedModel = buildRestaurantModel(null);
        String errorMessage = String.format(RestaurantConstants.ErrorMessages.NIT_ALREADY_EXISTS, requestDto.getNit());

        when(restaurantRequestMapper.toRestaurantModel(requestDto)).thenReturn(mappedModel);
        when(restaurantServicePort.saveRestaurant(mappedModel))
                .thenThrow(new ResourceAlreadyExistsException(DomainErrorCode.RESTAURANT_NIT_ALREADY_EXISTS, errorMessage));

        ResourceAlreadyExistsException exception = assertThrows(
                ResourceAlreadyExistsException.class,
                () -> restaurantHandler.createRestaurant(requestDto)
        );

        assertEquals(errorMessage, exception.getMessage());
        verify(restaurantRequestMapper).toRestaurantModel(requestDto);
        verify(restaurantServicePort).saveRestaurant(mappedModel);
        verifyNoInteractions(restaurantResponseMapper);
    }

    private CreateRestaurantRequestDto buildRequestDto() {
        return new CreateRestaurantRequestDto(
                "La Pizzeria",
                "Calle 123 # 45-67",
                2L,
                "+573005698325",
                "https://example.com/logo.png",
                "900123456"
        );
    }

    private RestaurantModel buildRestaurantModel(Long id) {
        RestaurantModel restaurant = new RestaurantModel();
        restaurant.setId(id);
        restaurant.setName("La Pizzeria");
        restaurant.setAddress("Calle 123 # 45-67");
        restaurant.setOwnerId(2L);
        restaurant.setPhone("+573005698325");
        restaurant.setLogoUrl("https://example.com/logo.png");
        restaurant.setNit("900123456");
        return restaurant;
    }

    private RestaurantCreatedResponseDto buildResponseDto(Long id) {
        return new RestaurantCreatedResponseDto(
                id,
                "La Pizzeria",
                "Calle 123 # 45-67",
                2L,
                "+573005698325",
                "https://example.com/logo.png",
                "900123456"
        );
    }

}
