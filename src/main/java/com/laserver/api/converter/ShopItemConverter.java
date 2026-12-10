package com.laserver.api.converter;

import com.laserver.api.dto.shop.ShopItemVo;
import com.laserver.api.pojo.ShopItem;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ShopItemConverter {

    ShopItemVo toVo(ShopItem entity);
}
