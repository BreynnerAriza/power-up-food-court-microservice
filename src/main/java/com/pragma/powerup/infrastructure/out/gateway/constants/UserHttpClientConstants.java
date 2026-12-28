package com.pragma.powerup.infrastructure.out.gateway.constants;

public final class UserHttpClientConstants {

    private UserHttpClientConstants() {
        throw new IllegalStateException("Utility / Constants class");
    }

    public static final String BASE_PATH = "/api/v1/user";
    public static final String IS_OWNER_PATH = "/{id}/is-owner";
    public static final String ID_PATH_VARIABLE = "id";

}
