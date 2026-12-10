package com.laserver.api.converter;

import com.laserver.api.dto.economy.ForgeRateVo;
import com.laserver.api.pojo.ForgeRate;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * ForgeRate 映射器（MapStruct）。
 */
@Mapper(componentModel = "spring")
public interface ForgeRateConverter {

    @Mapping(target = "tierCompletion", expression = "java(entity.getTierCompletion() != null ? entity.getTierCompletion() : 0.0)")
    @Mapping(target = "levelCompletion", expression = "java(entity.getLevelCompletion() != null ? entity.getLevelCompletion() : 0.0)")
    @Mapping(target = "levelTierIndex", expression = "java(entity.getLevelTierIndex() != null ? entity.getLevelTierIndex() : 0L)")
    @Mapping(target = "levelTierCount", expression = "java(entity.getLevelTierCount() != null ? entity.getLevelTierCount() : 0L)")
    @Mapping(target = "resetAcknowledged", expression = "java(Boolean.TRUE.equals(entity.getResetAcknowledged()))")
    @Mapping(target = "enabled", expression = "java(Boolean.TRUE.equals(entity.getEnabled()))")
    ForgeRateVo toVo(ForgeRate entity);
}
