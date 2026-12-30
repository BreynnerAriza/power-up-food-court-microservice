package com.pragma.powerup.application.dto.request;

import com.pragma.powerup.application.openapi.DishSchemaConstants;
import com.pragma.powerup.domain.constants.DishConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = DishSchemaConstants.Dtos.UPDATE_DISH_REQUEST_DESCRIPTION)
public class UpdateDishRequestDto {

    @NotNull(message = DishConstants.ErrorMessages.PRICE_REQUIRED)
    @Positive(message = DishConstants.ErrorMessages.PRICE_MUST_BE_POSITIVE)
    @Schema(description = DishSchemaConstants.Fields.PRICE_DESCRIPTION, example = DishSchemaConstants.Fields.PRICE_EXAMPLE)
    private Integer price;

    @NotBlank(message = DishConstants.ErrorMessages.DESCRIPTION_REQUIRED)
    @Schema(description = DishSchemaConstants.Fields.DESCRIPTION_DESCRIPTION, example = DishSchemaConstants.Fields.DESCRIPTION_EXAMPLE)
    private String description;

}
