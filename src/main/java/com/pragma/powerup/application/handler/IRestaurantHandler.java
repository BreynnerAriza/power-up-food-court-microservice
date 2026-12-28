package com.pragma.powerup.application.handler;

import com.pragma.powerup.application.dto.request.CreateRestaurantRequestDto;
import com.pragma.powerup.application.dto.response.RestaurantCreatedResponseDto;

public interface IRestaurantHandler {

    RestaurantCreatedResponseDto createRestaurant(CreateRestaurantRequestDto createRestaurantRequestDto);

}
