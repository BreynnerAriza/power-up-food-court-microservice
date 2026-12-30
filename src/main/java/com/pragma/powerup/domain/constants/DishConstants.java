package com.pragma.powerup.domain.constants;

public final class DishConstants {

    private DishConstants() {
        throw new IllegalStateException("Utility / Constants class");
    }

    public static final class ErrorMessages {

        private ErrorMessages() {
            throw new IllegalStateException("Utility / Constants class");
        }

        public static final String DISH_DATA_REQUIRED = "Dish data is required.";
        public static final String DISH_ID_REQUIRED = "Dish ID is required.";
        public static final String DISH_NOT_FOUND = "Dish with id '%d' does not exist.";

        public static final String NAME_REQUIRED = "Name is required.";

        public static final String PRICE_REQUIRED = "Price is required.";
        public static final String PRICE_MUST_BE_POSITIVE = "Price must be a positive integer greater than 0.";

        public static final String DESCRIPTION_REQUIRED = "Description is required.";

        public static final String IMAGE_URL_REQUIRED = "Image URL is required.";

        public static final String CATEGORY_ID_REQUIRED = "Category ID is required.";
        public static final String CATEGORY_NOT_FOUND = "Category with id '%d' does not exist.";

        public static final String RESTAURANT_ID_REQUIRED = "Restaurant ID is required.";
        public static final String RESTAURANT_NOT_FOUND = "Restaurant with id '%d' does not exist.";

    }

}
