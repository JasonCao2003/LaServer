package com.laserver.api.converter;

import com.laserver.api.dto.status.StatusUnlockVo;
import com.laserver.api.pojo.StatusUnlock;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * StatusUnlock 映射器（MapStruct）。
 */
@Mapper(componentModel = "spring")
public interface StatusUnlockConverter {

    @Mapping(source = "unlockType", target = "type")
    StatusUnlockVo toVo(StatusUnlock entity);
}
