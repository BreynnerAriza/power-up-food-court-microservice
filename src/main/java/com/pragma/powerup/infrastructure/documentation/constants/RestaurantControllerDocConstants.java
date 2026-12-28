package com.pragma.powerup.infrastructure.documentation.constants;

public final class RestaurantControllerDocConstants {

    private RestaurantControllerDocConstants() {
        throw new IllegalStateException("Utility / Documentation constants class");
    }

    public static final class Common {

        private Common() {
            throw new IllegalStateException("Utility / Documentation constants class");
        }

        public static final String RESPONSE_201_CODE = "201";
        public static final String RESPONSE_400_CODE = "400";
        public static final String RESPONSE_404_CODE = "404";
        public static final String RESPONSE_409_CODE = "409";

    }

    public static final class CreateRestaurant {

        private CreateRestaurant() {
            throw new IllegalStateException("Utility / Documentation constants class");
        }

        public static final String SUMMARY = "Create a new restaurant";
        public static final String RESPONSE_201_DESCRIPTION = "Restaurant created successfully";
        public static final String RESPONSE_400_DESCRIPTION = "Invalid input data or owner is not valid";
        public static final String RESPONSE_404_DESCRIPTION = "Owner not found";
        public static final String RESPONSE_409_DESCRIPTION = "Restaurant already exists";

    }

}
