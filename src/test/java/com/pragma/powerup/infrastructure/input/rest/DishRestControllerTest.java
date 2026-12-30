package com.pragma.powerup.infrastructure.input.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pragma.powerup.application.dto.request.CreateDishRequestDto;
import com.pragma.powerup.application.dto.request.UpdateDishRequestDto;
import com.pragma.powerup.application.handler.IDishHandler;
import com.pragma.powerup.domain.constants.DishConstants;
import com.pragma.powerup.domain.exception.DomainErrorCode;
import com.pragma.powerup.domain.exception.ResourceNotFoundException;
import com.pragma.powerup.infrastructure.exceptionhandler.ExceptionResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DishRestController.class)
class DishRestControllerTest {

    private static final String CREATE_DISH_URL = "/api/v1/dish";
    private static final String UPDATE_DISH_URL = "/api/v1/dish/{id}";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private IDishHandler dishHandler;

    @Test
    @DisplayName("Should return 201 with empty body when request is valid")
    void createDish_ShouldReturn201_WhenRequestIsValid() throws Exception {
        CreateDishRequestDto requestDto = buildValidRequest();

        ResultActions response = mockMvc.perform(post(CREATE_DISH_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)));

        response.andExpect(status().isCreated())
                .andExpect(content().string(""));

        verify(dishHandler).createDish(any(CreateDishRequestDto.class));
    }

    @Test
    @DisplayName("Should return 400 and validation error details when request fields are invalid")
    void createDish_ShouldReturn400_WhenRequestFieldsAreInvalid() throws Exception {
        CreateDishRequestDto invalidRequest = new CreateDishRequestDto(
                "",
                0,
                "",
                "",
                null,
                null
        );

        ResultActions response = mockMvc.perform(post(CREATE_DISH_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)));

        response.andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value(ExceptionResponse.VALIDATION_ERROR.getTitle()))
                .andExpect(jsonPath("$.type").value(ExceptionResponse.VALIDATION_ERROR.getUri()))
                .andExpect(jsonPath("$.detail").value(containsString(DishConstants.ErrorMessages.NAME_REQUIRED)))
                .andExpect(jsonPath("$.detail").value(containsString(DishConstants.ErrorMessages.PRICE_MUST_BE_POSITIVE)))
                .andExpect(jsonPath("$.detail").value(containsString(DishConstants.ErrorMessages.DESCRIPTION_REQUIRED)))
                .andExpect(jsonPath("$.detail").value(containsString(DishConstants.ErrorMessages.IMAGE_URL_REQUIRED)))
                .andExpect(jsonPath("$.detail").value(containsString(DishConstants.ErrorMessages.CATEGORY_ID_REQUIRED)))
                .andExpect(jsonPath("$.detail").value(containsString(DishConstants.ErrorMessages.RESTAURANT_ID_REQUIRED)))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.instance").value(CREATE_DISH_URL));

        verifyNoInteractions(dishHandler);
    }

    @Test
    @DisplayName("Should return 404 problem detail when restaurant or category does not exist")
    void createDish_ShouldReturn404_WhenResourceNotFound() throws Exception {
        CreateDishRequestDto requestDto = buildValidRequest();
        String errorMessage = String.format(DishConstants.ErrorMessages.RESTAURANT_NOT_FOUND, requestDto.getRestaurantId());
        doThrow(new ResourceNotFoundException(DomainErrorCode.RESTAURANT_NOT_FOUND, errorMessage))
                .when(dishHandler).createDish(any(CreateDishRequestDto.class));

        ResultActions response = mockMvc.perform(post(CREATE_DISH_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)));

        response.andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value(ExceptionResponse.NO_DATA_FOUND.getTitle()))
                .andExpect(jsonPath("$.type").value(ExceptionResponse.NO_DATA_FOUND.getUri()))
                .andExpect(jsonPath("$.code").value(DomainErrorCode.RESTAURANT_NOT_FOUND.name()))
                .andExpect(jsonPath("$.detail").value(errorMessage))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.instance").value(CREATE_DISH_URL));

        verify(dishHandler).createDish(any(CreateDishRequestDto.class));
    }

    @Test
    @DisplayName("Should return 400 and malformed JSON problem detail when request body is invalid JSON")
    void createDish_ShouldReturn400_WhenJsonIsMalformed() throws Exception {
        ResultActions response = mockMvc.perform(post(CREATE_DISH_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid-json}"));

        response.andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value(ExceptionResponse.MALFORMED_JSON.getTitle()))
                .andExpect(jsonPath("$.type").value(ExceptionResponse.MALFORMED_JSON.getUri()))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.instance").value(CREATE_DISH_URL));

        verifyNoInteractions(dishHandler);
    }

    @Test
    @DisplayName("Should return 204 with empty body when update dish request is valid")
    void updateDish_ShouldReturn204_WhenRequestIsValid() throws Exception {
        UpdateDishRequestDto requestDto = new UpdateDishRequestDto(38000, "Nueva descripcion");

        ResultActions response = mockMvc.perform(patch(UPDATE_DISH_URL, 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)));

        response.andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(dishHandler).updateDish(eq(1L), any(UpdateDishRequestDto.class));
    }

    @Test
    @DisplayName("Should return 400 and validation error details when update dish fields are invalid")
    void updateDish_ShouldReturn400_WhenRequestFieldsAreInvalid() throws Exception {
        UpdateDishRequestDto invalidRequest = new UpdateDishRequestDto(0, "");

        ResultActions response = mockMvc.perform(patch(UPDATE_DISH_URL, 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)));

        response.andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value(ExceptionResponse.VALIDATION_ERROR.getTitle()))
                .andExpect(jsonPath("$.type").value(ExceptionResponse.VALIDATION_ERROR.getUri()))
                .andExpect(jsonPath("$.detail").value(containsString(DishConstants.ErrorMessages.PRICE_MUST_BE_POSITIVE)))
                .andExpect(jsonPath("$.detail").value(containsString(DishConstants.ErrorMessages.DESCRIPTION_REQUIRED)))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.instance").value("/api/v1/dish/1"));

        verifyNoInteractions(dishHandler);
    }

    @Test
    @DisplayName("Should return 404 problem detail when dish to update does not exist")
    void updateDish_ShouldReturn404_WhenDishNotFound() throws Exception {
        UpdateDishRequestDto requestDto = new UpdateDishRequestDto(38000, "Nueva descripcion");
        String errorMessage = String.format(DishConstants.ErrorMessages.DISH_NOT_FOUND, 99L);
        doThrow(new ResourceNotFoundException(DomainErrorCode.DISH_NOT_FOUND, errorMessage))
                .when(dishHandler).updateDish(eq(99L), any(UpdateDishRequestDto.class));

        ResultActions response = mockMvc.perform(patch(UPDATE_DISH_URL, 99L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)));

        response.andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value(ExceptionResponse.NO_DATA_FOUND.getTitle()))
                .andExpect(jsonPath("$.type").value(ExceptionResponse.NO_DATA_FOUND.getUri()))
                .andExpect(jsonPath("$.code").value(DomainErrorCode.DISH_NOT_FOUND.name()))
                .andExpect(jsonPath("$.detail").value(errorMessage))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.instance").value("/api/v1/dish/99"));

        verify(dishHandler).updateDish(eq(99L), any(UpdateDishRequestDto.class));
    }

    private CreateDishRequestDto buildValidRequest() {
        return new CreateDishRequestDto(
                "Bandeja Paisa",
                32000,
                "Frijoles, arroz, carne molida y huevo",
                "https://example.com/bandeja-paisa.png",
                1L,
                2L
        );
    }

}
