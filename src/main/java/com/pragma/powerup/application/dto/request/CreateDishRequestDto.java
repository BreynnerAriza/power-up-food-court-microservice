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
@Schema(description = DishSchemaConstants.Dtos.CREATE_DISH_REQUEST_DESCRIPTION)
public class CreateDishRequestDto {

    @NotBlank(message = DishConstants.ErrorMessages.NAME_REQUIRED)
    @Schema(description = DishSchemaConstants.Fields.NAME_DESCRIPTION, example = DishSchemaConstants.Fields.NAME_EXAMPLE)
    private String name;

    @NotNull(message = DishConstants.ErrorMessages.PRICE_REQUIRED)
    @Positive(message = DishConstants.ErrorMessages.PRICE_MUST_BE_POSITIVE)
    @Schema(description = DishSchemaConstants.Fields.PRICE_DESCRIPTION, example = DishSchemaConstants.Fields.PRICE_EXAMPLE)
    private Integer price;

    @NotBlank(message = DishConstants.ErrorMessages.DESCRIPTION_REQUIRED)
    @Schema(description = DishSchemaConstants.Fields.DESCRIPTION_DESCRIPTION, example = DishSchemaConstants.Fields.DESCRIPTION_EXAMPLE)
    private String description;

    @NotBlank(message = DishConstants.ErrorMessages.IMAGE_URL_REQUIRED)
    @Schema(description = DishSchemaConstants.Fields.IMAGE_URL_DESCRIPTION, example = DishSchemaConstants.Fields.IMAGE_URL_EXAMPLE)
    private String imageUrl;

    @NotNull(message = DishConstants.ErrorMessages.CATEGORY_ID_REQUIRED)
    @Schema(description = DishSchemaConstants.Fields.CATEGORY_ID_DESCRIPTION, example = DishSchemaConstants.Fields.CATEGORY_ID_EXAMPLE)
    private Long categoryId;

    @NotNull(message = DishConstants.ErrorMessages.RESTAURANT_ID_REQUIRED)
    @Schema(description = DishSchemaConstants.Fields.RESTAURANT_ID_DESCRIPTION, example = DishSchemaConstants.Fields.RESTAURANT_ID_EXAMPLE)
    private Long restaurantId;

}
