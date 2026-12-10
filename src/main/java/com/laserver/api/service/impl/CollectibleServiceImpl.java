package com.laserver.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laserver.api.mapper.CollectibleMapper;
import com.laserver.api.pojo.Collectible;
import com.laserver.api.service.CollectibleService;
import org.springframework.stereotype.Service;

@Service
public class CollectibleServiceImpl extends ServiceImpl<CollectibleMapper, Collectible>
        implements CollectibleService {
}
