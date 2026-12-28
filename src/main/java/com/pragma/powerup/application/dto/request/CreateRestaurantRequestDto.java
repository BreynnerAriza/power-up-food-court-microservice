package com.pragma.powerup.application.dto.request;

import com.pragma.powerup.application.openapi.RestaurantSchemaConstants;
import com.pragma.powerup.domain.constants.RestaurantConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = RestaurantSchemaConstants.Dtos.CREATE_RESTAURANT_REQUEST_DESCRIPTION)
public class CreateRestaurantRequestDto {

    @NotBlank(message = RestaurantConstants.ErrorMessages.NAME_REQUIRED)
    @Schema(description = RestaurantSchemaConstants.Fields.NAME_DESCRIPTION, example = RestaurantSchemaConstants.Fields.NAME_EXAMPLE)
    private String name;

    @NotBlank(message = RestaurantConstants.ErrorMessages.ADDRESS_REQUIRED)
    @Schema(description = RestaurantSchemaConstants.Fields.ADDRESS_DESCRIPTION, example = RestaurantSchemaConstants.Fields.ADDRESS_EXAMPLE)
    private String address;

    @NotNull(message = RestaurantConstants.ErrorMessages.OWNER_ID_REQUIRED)
    @Schema(description = RestaurantSchemaConstants.Fields.OWNER_ID_DESCRIPTION, example = RestaurantSchemaConstants.Fields.OWNER_ID_EXAMPLE)
    private Long ownerId;

    @NotBlank(message = RestaurantConstants.ErrorMessages.PHONE_REQUIRED)
    @Pattern(regexp = RestaurantConstants.Rules.PHONE_REGEX, message = RestaurantConstants.ErrorMessages.PHONE_INVALID_FORMAT)
    @Schema(description = RestaurantSchemaConstants.Fields.PHONE_DESCRIPTION, example = RestaurantSchemaConstants.Fields.PHONE_EXAMPLE)
    private String phone;

    @NotBlank(message = RestaurantConstants.ErrorMessages.LOGO_URL_REQUIRED)
    @Schema(description = RestaurantSchemaConstants.Fields.LOGO_URL_DESCRIPTION, example = RestaurantSchemaConstants.Fields.LOGO_URL_EXAMPLE)
    private String logoUrl;

    @NotBlank(message = RestaurantConstants.ErrorMessages.NIT_REQUIRED)
    @Pattern(regexp = RestaurantConstants.Rules.NIT_REGEX, message = RestaurantConstants.ErrorMessages.NIT_INVALID_FORMAT)
    @Schema(description = RestaurantSchemaConstants.Fields.NIT_DESCRIPTION, example = RestaurantSchemaConstants.Fields.NIT_EXAMPLE)
    private String nit;

}
