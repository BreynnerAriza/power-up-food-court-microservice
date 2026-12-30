package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.request.CreateDishRequestDto;
import com.pragma.powerup.application.dto.request.UpdateDishRequestDto;
import com.pragma.powerup.application.handler.IDishHandler;
import com.pragma.powerup.infrastructure.documentation.annotations.CreateDishDoc;
import com.pragma.powerup.infrastructure.documentation.annotations.UpdateDishDoc;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dish")
@RequiredArgsConstructor
public class DishRestController {

    private final IDishHandler dishHandler;

    @CreateDishDoc
    @PostMapping
    public ResponseEntity<Void> createDish(
            @Valid @RequestBody CreateDishRequestDto createDishRequestDto
    ) {
        dishHandler.createDish(createDishRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @UpdateDishDoc
    @PatchMapping("/{id}")
    public ResponseEntity<Void> updateDish(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDishRequestDto updateDishRequestDto
    ) {
        dishHandler.updateDish(id, updateDishRequestDto);
        return ResponseEntity.noContent().build();
    }

}
