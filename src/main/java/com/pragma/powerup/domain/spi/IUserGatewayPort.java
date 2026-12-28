package com.pragma.powerup.domain.spi;

public interface IUserGatewayPort {

    boolean isOwner(Long userId);

}
