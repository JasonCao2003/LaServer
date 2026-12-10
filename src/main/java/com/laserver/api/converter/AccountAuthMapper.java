package com.laserver.api.converter;

import com.laserver.api.dto.auth.AuthInfoVo;
import com.laserver.api.pojo.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * 认证相关对象映射器（MapStruct）。
 */
@Mapper(componentModel = "spring")
public interface AccountAuthMapper {

    @Mapping(source = "user.id", target = "user")
    @Mapping(source = "deviceId", target = "device")
    @Mapping(source = "clientKey", target = "key")
    @Mapping(source = "user.recoveryToken", target = "recoveryToken")
    AuthInfoVo toAuthInfoVo(User user, String deviceId, String clientKey);
}
