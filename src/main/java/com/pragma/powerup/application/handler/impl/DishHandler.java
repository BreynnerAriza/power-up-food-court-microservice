package com.pragma.powerup.application.handler.impl;

import com.pragma.powerup.application.dto.request.CreateDishRequestDto;
import com.pragma.powerup.application.dto.request.UpdateDishRequestDto;
import com.pragma.powerup.application.handler.IDishHandler;
import com.pragma.powerup.application.mapper.IDishRequestMapper;
import com.pragma.powerup.domain.api.IDishServicePort;
import com.pragma.powerup.domain.model.DishModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DishHandler implements IDishHandler {

    private final IDishRequestMapper dishRequestMapper;
    private final IDishServicePort dishServicePort;

    @Override
    public void createDish(CreateDishRequestDto createDishRequestDto) {
        DishModel dishModel = dishRequestMapper.toDishModel(createDishRequestDto);
        dishServicePort.saveDish(dishModel);
    }

    @Override
    public void updateDish(Long dishId, UpdateDishRequestDto updateDishRequestDto) {
        DishModel dishModel = dishRequestMapper.toDishModel(updateDishRequestDto);
        dishServicePort.updateDish(dishId, dishModel);
    }

}
