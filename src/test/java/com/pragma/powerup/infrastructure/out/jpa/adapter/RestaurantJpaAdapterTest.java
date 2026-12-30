package com.pragma.powerup.infrastructure.out.jpa.adapter;

import com.pragma.powerup.domain.model.RestaurantModel;
import com.pragma.powerup.infrastructure.out.jpa.entity.RestaurantEntity;
import com.pragma.powerup.infrastructure.out.jpa.mapper.IRestaurantEntityMapper;
import com.pragma.powerup.infrastructure.out.jpa.repository.IRestaurantRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantJpaAdapterTest {

    @Mock
    private IRestaurantRepository restaurantRepository;

    @Mock
    private IRestaurantEntityMapper restaurantEntityMapper;

    @InjectMocks
    private RestaurantJpaAdapter restaurantJpaAdapter;

    @Test
    @DisplayName("Should map restaurant, persist entity, and return model mapped from saved entity")
    void saveRestaurant_ShouldReturnSavedRestaurantModel_WhenRestaurantIsPersisted() {
        RestaurantModel inputModel = buildRestaurantModel(null);
        RestaurantEntity mappedEntity = buildRestaurantEntity(null);
        RestaurantEntity savedEntity = buildRestaurantEntity(1L);
        RestaurantModel expectedModel = buildRestaurantModel(1L);

        when(restaurantEntityMapper.toEntity(inputModel)).thenReturn(mappedEntity);
        when(restaurantRepository.save(mappedEntity)).thenReturn(savedEntity);
        when(restaurantEntityMapper.toModel(savedEntity)).thenReturn(expectedModel);

        RestaurantModel result = restaurantJpaAdapter.saveRestaurant(inputModel);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(expectedModel.getName(), result.getName());
        assertEquals(expectedModel.getAddress(), result.getAddress());
        assertEquals(expectedModel.getOwnerId(), result.getOwnerId());
        assertEquals(expectedModel.getPhone(), result.getPhone());
        assertEquals(expectedModel.getLogoUrl(), result.getLogoUrl());
        assertEquals(expectedModel.getNit(), result.getNit());
        verify(restaurantEntityMapper).toEntity(inputModel);
        verify(restaurantRepository).save(mappedEntity);
        verify(restaurantEntityMapper).toModel(savedEntity);
    }

    @Test
    @DisplayName("Should return true when NIT exists in repository")
    void existsNit_ShouldReturnTrue_WhenNitExists() {
        when(restaurantRepository.existsByNit("900123456")).thenReturn(true);

        boolean result = restaurantJpaAdapter.existsNit("900123456");

        assertTrue(result);
        verify(restaurantRepository).existsByNit("900123456");
    }

    @Test
    @DisplayName("Should return false when NIT does not exist in repository")
    void existsNit_ShouldReturnFalse_WhenNitDoesNotExist() {
        when(restaurantRepository.existsByNit("900123456")).thenReturn(false);

        boolean result = restaurantJpaAdapter.existsNit("900123456");

        assertFalse(result);
        verify(restaurantRepository).existsByNit("900123456");
    }

    @Test
    @DisplayName("Should return true when restaurant ID exists in repository")
    void existsById_ShouldReturnTrue_WhenRestaurantExists() {
        when(restaurantRepository.existsById(1L)).thenReturn(true);

        boolean result = restaurantJpaAdapter.existsById(1L);

        assertTrue(result);
        verify(restaurantRepository).existsById(1L);
    }

    @Test
    @DisplayName("Should return false when restaurant ID does not exist in repository")
    void existsById_ShouldReturnFalse_WhenRestaurantDoesNotExist() {
        when(restaurantRepository.existsById(1L)).thenReturn(false);

        boolean result = restaurantJpaAdapter.existsById(1L);

        assertFalse(result);
        verify(restaurantRepository).existsById(1L);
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

    private RestaurantEntity buildRestaurantEntity(Long id) {
        RestaurantEntity entity = new RestaurantEntity();
        entity.setId(id);
        entity.setName("La Pizzeria");
        entity.setAddress("Calle 123 # 45-67");
        entity.setOwnerId(2L);
        entity.setPhone("+573005698325");
        entity.setLogoUrl("https://example.com/logo.png");
        entity.setNit("900123456");
        return entity;
    }

}
