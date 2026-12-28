package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.request.CreateRestaurantRequestDto;
import com.pragma.powerup.application.dto.response.RestaurantCreatedResponseDto;
import com.pragma.powerup.application.handler.IRestaurantHandler;
import com.pragma.powerup.infrastructure.documentation.annotations.CreateRestaurantDoc;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/restaurant")
@RequiredArgsConstructor
public class RestaurantRestController {

    private final IRestaurantHandler restaurantHandler;

    @CreateRestaurantDoc
    @PostMapping
    public ResponseEntity<RestaurantCreatedResponseDto> createRestaurant(
            @Valid @RequestBody CreateRestaurantRequestDto createRestaurantRequestDto
    ) {
        return new ResponseEntity<>(restaurantHandler.createRestaurant(createRestaurantRequestDto), HttpStatus.CREATED);
    }

}
