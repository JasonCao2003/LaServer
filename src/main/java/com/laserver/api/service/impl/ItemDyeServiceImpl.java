package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.ItemDyeMapper;
import com.laserver.api.pojo.ItemDye;
import com.laserver.api.service.ItemDyeService;
import org.springframework.stereotype.Service;

@Service
public class ItemDyeServiceImpl extends ServiceImpl<ItemDyeMapper, ItemDye>
        implements ItemDyeService {
}
