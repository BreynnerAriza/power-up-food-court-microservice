package com.pragma.powerup.application.openapi;

public final class DishSchemaConstants {

    private DishSchemaConstants() {
        throw new IllegalStateException("Utility / Constants class");
    }

    public static final class Dtos {

        private Dtos() {
            throw new IllegalStateException("Utility / Constants class");
        }

        public static final String CREATE_DISH_REQUEST_DESCRIPTION = "Request model for creating a dish";
        public static final String UPDATE_DISH_REQUEST_DESCRIPTION = "Request model for updating a dish price and description";

    }

    public static final class Fields {

        private Fields() {
            throw new IllegalStateException("Utility / Constants class");
        }

        public static final String NAME_DESCRIPTION = "Dish name";
        public static final String NAME_EXAMPLE = "Bandeja Paisa";

        public static final String PRICE_DESCRIPTION = "Dish price (positive integer greater than 0)";
        public static final String PRICE_EXAMPLE = "32000";

        public static final String DESCRIPTION_DESCRIPTION = "Dish description";
        public static final String DESCRIPTION_EXAMPLE = "Traditional platter with beans, rice, ground beef, pork belly, egg, plantain, and avocado";

        public static final String IMAGE_URL_DESCRIPTION = "URL of the dish image";
        public static final String IMAGE_URL_EXAMPLE = "https://example.com/bandeja-paisa.png";

        public static final String CATEGORY_ID_DESCRIPTION = "Identifier of the dish category";
        public static final String CATEGORY_ID_EXAMPLE = "1";

        public static final String RESTAURANT_ID_DESCRIPTION = "Identifier of the restaurant offering the dish";
        public static final String RESTAURANT_ID_EXAMPLE = "1";

    }

}
