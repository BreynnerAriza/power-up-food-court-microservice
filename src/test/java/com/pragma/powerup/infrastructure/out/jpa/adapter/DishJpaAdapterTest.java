package com.pragma.powerup.infrastructure.out.jpa.adapter;

import com.pragma.powerup.domain.model.DishModel;
import com.pragma.powerup.infrastructure.out.jpa.entity.CategoryEntity;
import com.pragma.powerup.infrastructure.out.jpa.entity.DishEntity;
import com.pragma.powerup.infrastructure.out.jpa.entity.RestaurantEntity;
import com.pragma.powerup.infrastructure.out.jpa.mapper.IDishEntityMapper;
import com.pragma.powerup.infrastructure.out.jpa.repository.IDishRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DishJpaAdapterTest {

    @Mock
    private IDishRepository dishRepository;

    @Mock
    private IDishEntityMapper dishEntityMapper;

    @InjectMocks
    private DishJpaAdapter dishJpaAdapter;

    @Test
    @DisplayName("Should map dish model to entity and persist it in repository")
    void saveDish_ShouldMapAndPersistDishEntity_WhenCalled() {
        DishModel dishModel = buildDishModel();
        DishEntity dishEntity = buildDishEntity();

        when(dishEntityMapper.toEntity(dishModel)).thenReturn(dishEntity);

        dishJpaAdapter.saveDish(dishModel);

        verify(dishEntityMapper).toEntity(dishModel);
        verify(dishRepository).save(dishEntity);
    }

    @Test
    @DisplayName("Should return mapped dish model when dish exists in repository")
    void findById_ShouldReturnDishModel_WhenDishExists() {
        DishEntity dishEntity = buildDishEntity();
        dishEntity.setId(1L);
        DishModel expectedModel = buildDishModel();
        expectedModel.setId(1L);

        when(dishRepository.findById(1L)).thenReturn(Optional.of(dishEntity));
        when(dishEntityMapper.toModel(dishEntity)).thenReturn(expectedModel);

        Optional<DishModel> result = dishJpaAdapter.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
        assertEquals(expectedModel.getName(), result.get().getName());
        assertEquals(expectedModel.getPrice(), result.get().getPrice());
        verify(dishRepository).findById(1L);
        verify(dishEntityMapper).toModel(dishEntity);
    }

    @Test
    @DisplayName("Should return empty optional when dish does not exist in repository")
    void findById_ShouldReturnEmptyOptional_WhenDishDoesNotExist() {
        when(dishRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<DishModel> result = dishJpaAdapter.findById(99L);

        assertTrue(result.isEmpty());
        verify(dishRepository).findById(99L);
        verifyNoInteractions(dishEntityMapper);
    }

    private DishModel buildDishModel() {
        DishModel dish = new DishModel();
        dish.setName("Bandeja Paisa");
        dish.setPrice(32000);
        dish.setDescription("Frijoles, arroz, carne molida y huevo");
        dish.setImageUrl("https://example.com/bandeja-paisa.png");
        dish.setCategoryId(1L);
        dish.setRestaurantId(2L);
        dish.setActive(true);
        return dish;
    }

    private DishEntity buildDishEntity() {
        CategoryEntity category = new CategoryEntity();
        category.setId(1L);

        RestaurantEntity restaurant = new RestaurantEntity();
        restaurant.setId(2L);

        DishEntity entity = new DishEntity();
        entity.setName("Bandeja Paisa");
        entity.setPrice(32000);
        entity.setDescription("Frijoles, arroz, carne molida y huevo");
        entity.setImageUrl("https://example.com/bandeja-paisa.png");
        entity.setCategory(category);
        entity.setRestaurant(restaurant);
        entity.setActive(true);
        return entity;
    }

}
