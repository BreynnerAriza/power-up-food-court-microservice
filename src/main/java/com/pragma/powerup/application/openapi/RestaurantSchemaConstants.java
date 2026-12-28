package com.pragma.powerup.application.openapi;

public final class RestaurantSchemaConstants {

    private RestaurantSchemaConstants() {
        throw new IllegalStateException("Utility / Constants class");
    }

    public static final class Dtos {

        private Dtos() {
            throw new IllegalStateException("Utility / Constants class");
        }

        public static final String CREATE_RESTAURANT_REQUEST_DESCRIPTION = "Request model for creating a restaurant";
        public static final String RESTAURANT_CREATED_RESPONSE_DESCRIPTION = "Response model with the successfully created restaurant data";

    }

    public static final class Fields {

        private Fields() {
            throw new IllegalStateException("Utility / Constants class");
        }

        public static final String ID_DESCRIPTION = "Unique restaurant identifier";
        public static final String ID_EXAMPLE = "1";

        public static final String NAME_DESCRIPTION = "Restaurant name (may contain numbers, but cannot be only numbers)";
        public static final String NAME_EXAMPLE = "El Buen Sabor";

        public static final String ADDRESS_DESCRIPTION = "Restaurant physical address";
        public static final String ADDRESS_EXAMPLE = "Calle 123 # 45-67";

        public static final String OWNER_ID_DESCRIPTION = "Identifier of the user who owns the restaurant";
        public static final String OWNER_ID_EXAMPLE = "2";

        public static final String PHONE_DESCRIPTION = "Phone number (up to 13 digits, may include the '+' prefix)";
        public static final String PHONE_EXAMPLE = "+573005698325";

        public static final String LOGO_URL_DESCRIPTION = "URL of the restaurant logo image";
        public static final String LOGO_URL_EXAMPLE = "https://example.com/logo.png";

        public static final String NIT_DESCRIPTION = "Unique numeric restaurant NIT";
        public static final String NIT_EXAMPLE = "900123456";

    }

}
