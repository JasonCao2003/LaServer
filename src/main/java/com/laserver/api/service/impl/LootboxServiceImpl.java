package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.LootboxMapper;
import com.laserver.api.pojo.Lootbox;
import com.laserver.api.service.LootboxService;
import org.springframework.stereotype.Service;

@Service
public class LootboxServiceImpl extends ServiceImpl<LootboxMapper, Lootbox>
        implements LootboxService {
}
