package com.pragma.powerup.infrastructure.documentation.annotations;

import com.pragma.powerup.infrastructure.documentation.constants.DishControllerDocConstants;
import com.pragma.powerup.infrastructure.documentation.constants.ProblemDetailDocConstants;
import com.pragma.powerup.infrastructure.documentation.schema.ProblemDetailDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Operation(summary = DishControllerDocConstants.CreateDish.SUMMARY)
@ApiResponses(value = {
        @ApiResponse(
                responseCode = DishControllerDocConstants.Common.RESPONSE_201_CODE,
                description = DishControllerDocConstants.CreateDish.RESPONSE_201_DESCRIPTION
        ),
        @ApiResponse(
                responseCode = DishControllerDocConstants.Common.RESPONSE_400_CODE,
                description = DishControllerDocConstants.CreateDish.RESPONSE_400_DESCRIPTION,
                content = @Content(
                        mediaType = ProblemDetailDocConstants.MEDIA_TYPE_PROBLEM_JSON,
                        schema = @Schema(implementation = ProblemDetailDoc.class)
                )
        ),
        @ApiResponse(
                responseCode = DishControllerDocConstants.Common.RESPONSE_404_CODE,
                description = DishControllerDocConstants.CreateDish.RESPONSE_404_DESCRIPTION,
                content = @Content(
                        mediaType = ProblemDetailDocConstants.MEDIA_TYPE_PROBLEM_JSON,
                        schema = @Schema(implementation = ProblemDetailDoc.class)
                )
        )
})
public @interface CreateDishDoc {
}
