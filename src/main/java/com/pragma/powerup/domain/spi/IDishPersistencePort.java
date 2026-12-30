package com.pragma.powerup.domain.spi;

import com.pragma.powerup.domain.model.DishModel;

import java.util.Optional;

public interface IDishPersistencePort {

    void saveDish(DishModel dishModel);

    Optional<DishModel> findById(Long id);

}
