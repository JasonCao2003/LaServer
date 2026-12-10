package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.ShopItemMapper;
import com.laserver.api.pojo.ShopItem;
import com.laserver.api.service.ShopItemService;
import org.springframework.stereotype.Service;

@Service
public class ShopItemServiceImpl extends ServiceImpl<ShopItemMapper, ShopItem>
        implements ShopItemService {
}
