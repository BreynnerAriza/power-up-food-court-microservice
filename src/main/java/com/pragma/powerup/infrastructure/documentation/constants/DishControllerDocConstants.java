package com.pragma.powerup.infrastructure.documentation.constants;

public final class DishControllerDocConstants {

    private DishControllerDocConstants() {
        throw new IllegalStateException("Utility / Documentation constants class");
    }

    public static final class Common {

        private Common() {
            throw new IllegalStateException("Utility / Documentation constants class");
        }

        public static final String RESPONSE_201_CODE = "201";
        public static final String RESPONSE_400_CODE = "400";
        public static final String RESPONSE_404_CODE = "404";

    }

    public static final class CreateDish {

        private CreateDish() {
            throw new IllegalStateException("Utility / Documentation constants class");
        }

        public static final String SUMMARY = "Create a new dish";
        public static final String RESPONSE_201_DESCRIPTION = "Dish created successfully";
        public static final String RESPONSE_400_DESCRIPTION = "Invalid input data";
        public static final String RESPONSE_404_DESCRIPTION = "Restaurant or category not found";

    }

}
