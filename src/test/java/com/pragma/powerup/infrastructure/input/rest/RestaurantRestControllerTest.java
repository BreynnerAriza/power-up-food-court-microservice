package com.pragma.powerup.infrastructure.input.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pragma.powerup.application.dto.request.CreateRestaurantRequestDto;
import com.pragma.powerup.application.dto.response.RestaurantCreatedResponseDto;
import com.pragma.powerup.application.handler.IRestaurantHandler;
import com.pragma.powerup.domain.constants.RestaurantConstants;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RestaurantRestController.class)
class RestaurantRestControllerTest {

    private static final String CREATE_RESTAURANT_URL = "/api/v1/restaurant";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private IRestaurantHandler restaurantHandler;

    @Test
    @DisplayName("Should return 201 and created restaurant response when request is valid")
    void createRestaurant_ShouldReturn201_WhenRequestIsValid() throws Exception {
        CreateRestaurantRequestDto requestDto = buildValidRequest();
        RestaurantCreatedResponseDto responseDto = buildResponseDto();
        when(restaurantHandler.createRestaurant(any(CreateRestaurantRequestDto.class))).thenReturn(responseDto);

        ResultActions response = mockMvc.perform(post(CREATE_RESTAURANT_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)));

        response.andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("La Pizzeria"))
                .andExpect(jsonPath("$.address").value("Calle 123 # 45-67"))
                .andExpect(jsonPath("$.ownerId").value(2L))
                .andExpect(jsonPath("$.phone").value("+573005698325"))
                .andExpect(jsonPath("$.logoUrl").value("https://example.com/logo.png"))
                .andExpect(jsonPath("$.nit").value("900123456"));

        verify(restaurantHandler).createRestaurant(any(CreateRestaurantRequestDto.class));
    }

    @Test
    @DisplayName("Should return 400 and validation error details when request fields are invalid")
    void createRestaurant_ShouldReturn400_WhenRequestFieldsAreInvalid() throws Exception {
        CreateRestaurantRequestDto invalidRequest = new CreateRestaurantRequestDto(
                "",
                "",
                null,
                "+5730056983251",
                "",
                "900ABC"
        );

        ResultActions response = mockMvc.perform(post(CREATE_RESTAURANT_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)));

        response.andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value(ExceptionResponse.VALIDATION_ERROR.getTitle()))
                .andExpect(jsonPath("$.type").value(ExceptionResponse.VALIDATION_ERROR.getUri()))
                .andExpect(jsonPath("$.detail").value(containsString(RestaurantConstants.ErrorMessages.NAME_REQUIRED)))
                .andExpect(jsonPath("$.detail").value(containsString(RestaurantConstants.ErrorMessages.ADDRESS_REQUIRED)))
                .andExpect(jsonPath("$.detail").value(containsString(RestaurantConstants.ErrorMessages.OWNER_ID_REQUIRED)))
                .andExpect(jsonPath("$.detail").value(containsString(RestaurantConstants.ErrorMessages.PHONE_INVALID_FORMAT)))
                .andExpect(jsonPath("$.detail").value(containsString(RestaurantConstants.ErrorMessages.LOGO_URL_REQUIRED)))
                .andExpect(jsonPath("$.detail").value(containsString(RestaurantConstants.ErrorMessages.NIT_INVALID_FORMAT)))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.instance").value(CREATE_RESTAURANT_URL));

        verifyNoInteractions(restaurantHandler);
    }

    @Test
    @DisplayName("Should return 400 and malformed JSON problem detail when request body is invalid JSON")
    void createRestaurant_ShouldReturn400_WhenJsonIsMalformed() throws Exception {
        ResultActions response = mockMvc.perform(post(CREATE_RESTAURANT_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid-json}"));

        response.andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value(ExceptionResponse.MALFORMED_JSON.getTitle()))
                .andExpect(jsonPath("$.type").value(ExceptionResponse.MALFORMED_JSON.getUri()))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.instance").value(CREATE_RESTAURANT_URL));

        verifyNoInteractions(restaurantHandler);
    }

    private CreateRestaurantRequestDto buildValidRequest() {
        return new CreateRestaurantRequestDto(
                "La Pizzeria",
                "Calle 123 # 45-67",
                2L,
                "+573005698325",
                "https://example.com/logo.png",
                "900123456"
        );
    }

    private RestaurantCreatedResponseDto buildResponseDto() {
        return new RestaurantCreatedResponseDto(
                1L,
                "La Pizzeria",
                "Calle 123 # 45-67",
                2L,
                "+573005698325",
                "https://example.com/logo.png",
                "900123456"
        );
    }

}
