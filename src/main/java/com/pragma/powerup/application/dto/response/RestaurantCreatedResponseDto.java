package com.pragma.powerup.application.dto.response;

import com.pragma.powerup.application.openapi.RestaurantSchemaConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = RestaurantSchemaConstants.Dtos.RESTAURANT_CREATED_RESPONSE_DESCRIPTION)
public class RestaurantCreatedResponseDto {

    @Schema(description = RestaurantSchemaConstants.Fields.ID_DESCRIPTION, example = RestaurantSchemaConstants.Fields.ID_EXAMPLE)
    private Long id;

    @Schema(description = RestaurantSchemaConstants.Fields.NAME_DESCRIPTION, example = RestaurantSchemaConstants.Fields.NAME_EXAMPLE)
    private String name;

    @Schema(description = RestaurantSchemaConstants.Fields.ADDRESS_DESCRIPTION, example = RestaurantSchemaConstants.Fields.ADDRESS_EXAMPLE)
    private String address;

    @Schema(description = RestaurantSchemaConstants.Fields.OWNER_ID_DESCRIPTION, example = RestaurantSchemaConstants.Fields.OWNER_ID_EXAMPLE)
    private Long ownerId;

    @Schema(description = RestaurantSchemaConstants.Fields.PHONE_DESCRIPTION, example = RestaurantSchemaConstants.Fields.PHONE_EXAMPLE)
    private String phone;

    @Schema(description = RestaurantSchemaConstants.Fields.LOGO_URL_DESCRIPTION, example = RestaurantSchemaConstants.Fields.LOGO_URL_EXAMPLE)
    private String logoUrl;

    @Schema(description = RestaurantSchemaConstants.Fields.NIT_DESCRIPTION, example = RestaurantSchemaConstants.Fields.NIT_EXAMPLE)
    private String nit;

}
