package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.constants.RestaurantConstants;
import com.pragma.powerup.domain.exception.DomainErrorCode;
import com.pragma.powerup.domain.exception.InvalidDataException;
import com.pragma.powerup.domain.exception.ResourceAlreadyExistsException;
import com.pragma.powerup.domain.model.RestaurantModel;
import com.pragma.powerup.domain.spi.IRestaurantPersistencePort;
import com.pragma.powerup.domain.spi.IUserGatewayPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantUseCaseTest {

    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;

    @Mock
    private IUserGatewayPort userGatewayPort;

    @InjectMocks
    private RestaurantUseCase restaurantUseCase;

    @Test
    @DisplayName("Should save restaurant when data is valid, NIT is unique, and owner is valid")
    void saveRestaurant_ShouldSaveRestaurant_WhenDataIsValid() {
        RestaurantModel restaurant = buildValidRestaurant();
        RestaurantModel persistedRestaurant = buildValidRestaurant();
        persistedRestaurant.setId(1L);
        ArgumentCaptor<RestaurantModel> restaurantCaptor = ArgumentCaptor.forClass(RestaurantModel.class);

        when(restaurantPersistencePort.existsNit(restaurant.getNit())).thenReturn(false);
        when(userGatewayPort.isOwner(restaurant.getOwnerId())).thenReturn(true);
        when(restaurantPersistencePort.saveRestaurant(any(RestaurantModel.class))).thenReturn(persistedRestaurant);

        RestaurantModel result = restaurantUseCase.saveRestaurant(restaurant);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("La Pizzeria", result.getName());
        assertEquals("Calle 123 # 45-67", result.getAddress());
        assertEquals(2L, result.getOwnerId());
        assertEquals("+573005698325", result.getPhone());
        assertEquals("https://example.com/logo.png", result.getLogoUrl());
        assertEquals("900123456", result.getNit());

        verify(restaurantPersistencePort).existsNit("900123456");
        verify(userGatewayPort).isOwner(2L);
        verify(restaurantPersistencePort).saveRestaurant(restaurantCaptor.capture());

        RestaurantModel savedArgument = restaurantCaptor.getValue();
        assertEquals("La Pizzeria", savedArgument.getName());
        assertEquals("Calle 123 # 45-67", savedArgument.getAddress());
        assertEquals(2L, savedArgument.getOwnerId());
        assertEquals("+573005698325", savedArgument.getPhone());
        assertEquals("https://example.com/logo.png", savedArgument.getLogoUrl());
        assertEquals("900123456", savedArgument.getNit());
    }

    @Test
    @DisplayName("Should throw InvalidDataException without calling ports when restaurant is null")
    void saveRestaurant_ShouldThrowInvalidDataException_WhenRestaurantIsNull() {
        RestaurantModel restaurant = null;

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> restaurantUseCase.saveRestaurant(restaurant)
        );

        assertEquals(RestaurantConstants.ErrorMessages.RESTAURANT_DATA_REQUIRED, exception.getMessage());
        verifyNoInteractions(restaurantPersistencePort, userGatewayPort);
    }

    @Test
    @DisplayName("Should throw InvalidDataException without calling ports when restaurant data is invalid")
    void saveRestaurant_ShouldThrowInvalidDataException_WhenRestaurantDataIsInvalid() {
        RestaurantModel restaurant = buildValidRestaurant();
        restaurant.setName("123456");

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> restaurantUseCase.saveRestaurant(restaurant)
        );

        assertTrue(exception.getErrors().contains(RestaurantConstants.ErrorMessages.NAME_ONLY_NUMBERS));
        verifyNoInteractions(restaurantPersistencePort, userGatewayPort);
    }

    @Test
    @DisplayName("Should throw ResourceAlreadyExistsException when NIT already exists")
    void saveRestaurant_ShouldThrowResourceAlreadyExistsException_WhenNitAlreadyExists() {
        RestaurantModel restaurant = buildValidRestaurant();
        when(restaurantPersistencePort.existsNit(restaurant.getNit())).thenReturn(true);

        ResourceAlreadyExistsException exception = assertThrows(
                ResourceAlreadyExistsException.class,
                () -> restaurantUseCase.saveRestaurant(restaurant)
        );

        assertEquals(DomainErrorCode.RESTAURANT_NIT_ALREADY_EXISTS, exception.getCode());
        assertEquals(
                String.format(RestaurantConstants.ErrorMessages.NIT_ALREADY_EXISTS, restaurant.getNit()),
                exception.getMessage()
        );
        verify(restaurantPersistencePort).existsNit(restaurant.getNit());
        verify(restaurantPersistencePort, never()).saveRestaurant(any());
        verifyNoInteractions(userGatewayPort);
    }

    @Test
    @DisplayName("Should throw InvalidDataException when user does not have the owner role")
    void saveRestaurant_ShouldThrowInvalidDataException_WhenOwnerIsNotValid() {
        RestaurantModel restaurant = buildValidRestaurant();
        when(restaurantPersistencePort.existsNit(restaurant.getNit())).thenReturn(false);
        when(userGatewayPort.isOwner(restaurant.getOwnerId())).thenReturn(false);

        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> restaurantUseCase.saveRestaurant(restaurant)
        );

        assertEquals(DomainErrorCode.OWNER_ROLE_INVALID, exception.getCode());
        assertEquals(
                String.format(RestaurantConstants.ErrorMessages.OWNER_NOT_VALID, restaurant.getOwnerId()),
                exception.getMessage()
        );
        verify(restaurantPersistencePort).existsNit(restaurant.getNit());
        verify(userGatewayPort).isOwner(restaurant.getOwnerId());
        verify(restaurantPersistencePort, never()).saveRestaurant(any());
    }

    private RestaurantModel buildValidRestaurant() {
        RestaurantModel restaurant = new RestaurantModel();
        restaurant.setName("La Pizzeria");
        restaurant.setAddress("Calle 123 # 45-67");
        restaurant.setOwnerId(2L);
        restaurant.setPhone("+573005698325");
        restaurant.setLogoUrl("https://example.com/logo.png");
        restaurant.setNit("900123456");
        return restaurant;
    }

}
