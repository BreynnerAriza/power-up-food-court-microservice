package com.pragma.powerup.domain.constants;

public final class RestaurantConstants {

    private RestaurantConstants() {
        throw new IllegalStateException("Utility / Constants class");
    }

    public static final class Rules {

        private Rules() {
            throw new IllegalStateException("Utility / Constants class");
        }

        public static final String NAME_ONLY_NUMBERS_REGEX = "^[0-9]+$";
        public static final String PHONE_REGEX = "^(\\+[0-9]{1,12}|[0-9]{1,13})$";
        public static final String NIT_REGEX = "^[0-9]+$";

    }

    public static final class ErrorMessages {

        private ErrorMessages() {
            throw new IllegalStateException("Utility / Constants class");
        }

        public static final String RESTAURANT_DATA_REQUIRED = "Restaurant data is required.";

        public static final String NAME_REQUIRED = "Name is required.";
        public static final String NAME_ONLY_NUMBERS = "Name cannot contain only numeric characters.";

        public static final String ADDRESS_REQUIRED = "Address is required.";

        public static final String PHONE_REQUIRED = "Phone number is required.";
        public static final String PHONE_INVALID_FORMAT = "Phone number must contain at most 13 numeric characters and may include the '+' symbol.";

        public static final String LOGO_URL_REQUIRED = "Logo URL is required.";

        public static final String NIT_REQUIRED = "NIT is required.";
        public static final String NIT_INVALID_FORMAT = "NIT must contain only numeric characters.";
        public static final String NIT_ALREADY_EXISTS = "A restaurant with NIT '%s' already exists.";

        public static final String OWNER_ID_REQUIRED = "Owner ID is required.";
        public static final String OWNER_NOT_FOUND = "Owner with id '%d' does not exist.";
        public static final String OWNER_NOT_VALID = "User with id '%d' does not have the owner role.";

    }

}
