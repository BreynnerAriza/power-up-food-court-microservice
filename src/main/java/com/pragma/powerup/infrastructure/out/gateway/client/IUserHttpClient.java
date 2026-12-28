package com.pragma.powerup.infrastructure.out.gateway.client;

import com.pragma.powerup.infrastructure.out.gateway.constants.UserHttpClientConstants;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange(
        url = UserHttpClientConstants.BASE_PATH,
        accept = MediaType.APPLICATION_JSON_VALUE,
        contentType = MediaType.APPLICATION_JSON_VALUE
)
public interface IUserHttpClient {

    @GetExchange(UserHttpClientConstants.IS_OWNER_PATH)
    Boolean isOwner(@PathVariable(UserHttpClientConstants.ID_PATH_VARIABLE) Long userId);

}
