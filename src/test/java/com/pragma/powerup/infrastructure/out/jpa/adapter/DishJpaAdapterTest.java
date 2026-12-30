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

import static org.mockito.Mockito.verify;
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
